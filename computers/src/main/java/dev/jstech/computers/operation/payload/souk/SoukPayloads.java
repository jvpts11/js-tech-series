/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.souk;

import dev.jstech.computers.client.os.CryptoWalletApp;
import dev.jstech.computers.client.os.web.SoukPage;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.teracoin.WalletPayloads;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.souk.SoukDelivery;
import dev.jstech.computers.souk.SoukFiles;
import dev.jstech.computers.souk.SoukItems;
import dev.jstech.computers.souk.SoukPath;
import dev.jstech.computers.souk.SoukPayments;
import dev.jstech.computers.souk.SoukService;
import dev.jstech.computers.souk.SoukSessions;
import dev.jstech.computers.souk.SoukSite;
import dev.jstech.computers.souk.SoukState;
import dev.jstech.computers.souk.SoukTicks;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.teracoin.Coldkeys;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

/**
 * The server's side of OpenSouk's pages (computers/docs/design/teracoin.md, "OpenSouk"): a page's ask goes to the
 * site the browser reached, by the same way its HTTP went, and what it asks is done there; the answer is the page's
 * view after it.
 */
public final class SoukPayloads {

    private SoukPayloads() {
    }

    /** Hands the payload registrar what OpenSouk's pages say, from the mod's payload registration. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, SoukPayload.Ask.TYPE, SoukPayload.Ask.STREAM_CODEC,
                ComputerAccess.machine(SoukPayload.Ask::host), SoukPayloads::handle);
        registrar.playToClient(SoukPayload.View.TYPE, SoukPayload.View.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> SoukPage.accept(payload)));
        registrar.playToClient(SoukPayload.PayOpen.TYPE, SoukPayload.PayOpen.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> CryptoWalletApp.askToPay(payload)));
    }

    /**
     * Does what {@code ask} asks for {@code player}, and the page's view after; null when the computer asking is
     * gone. A payment asked for also opens the computer's Crypto Wallet on it.
     */
    @Nullable
    public static SoukPayload.View answer(final SoukPayload.Ask ask, final ServerPlayer player,
                                          final ServerLevel level) {
        if (!(Hosts.at(level, ask.host()) instanceof IOsHost machine)) {
            return null;
        }
        final BlockEntity block = machine instanceof BlockEntity entity ? entity : null;
        final Optional<SoukService.Site> site = SoukService.reached(level, machine, block, ask.urlHost(),
                ask.secure());
        if (site.isEmpty()) {
            return SoukViews.down(ask);
        }
        final Asked c = new Asked(level, player, machine, ask, site.get(),
                SoukService.state(level.getServer(), site.get()));
        c.account = SoukSessions.account(ask.token(), c.site.id());
        c.token = c.account.isEmpty() ? "" : ask.token();
        act(c);
        SoukState.of(level.getServer()).noteChanges();
        return SoukViews.view(c);
    }

    private static void handle(final SoukPayload.Ask ask, final ServerPlayer player, final ServerLevel level) {
        final SoukPayload.View view = answer(ask, player, level);
        if (view != null) {
            PacketDistributor.sendToPlayer(player, view);
        }
    }

    private static void act(final Asked c) {
        final int action = c.ask.action();
        if (action == SoukActions.VIEW) {
            return;
        }
        if (action == SoukActions.JOIN) {
            join(c);
            return;
        }
        if (action == SoukActions.SIGN_IN) {
            signIn(c);
            return;
        }
        if (c.account.isEmpty()) {
            c.note = SoukActions.NOTE_SIGN_IN;
            return;
        }
        switch (action) {
            case SoukActions.SIGN_OUT -> {
                SoukSessions.close(c.token);
                c.token = "";
                c.account = "";
            }
            case SoukActions.SELL -> SoukSelling.sell(c);
            case SoukActions.PAY -> pay(c);
            case SoukActions.CONFIRM -> c.note = c.state.confirm(c.number(0), c.account).isEmpty()
                    ? SoukActions.NOTE_NOT_YOURS : SoukActions.NOTE_CONFIRMED;
            case SoukActions.DISPUTE -> c.note = c.state.dispute(c.number(0), c.account, c.arg(1))
                    ? SoukActions.NOTE_DISPUTED : SoukActions.NOTE_NOT_YOURS;
            case SoukActions.RATE -> c.note = c.state.rate(c.number(0), c.account, c.number(1))
                    ? SoukActions.NOTE_RATED : SoukActions.NOTE_NOT_YOURS;
            case SoukActions.DOWNLOAD -> download(c);
            case SoukActions.DECIDE, SoukActions.SET_FEE -> admin(c);
            case SoukActions.ADD_WALLET -> addWallet(c);
            case SoukActions.REMOVE_WALLET -> c.note = c.state.removeWallet(c.account, c.arg(0))
                    ? SoukActions.NOTE_WALLET_REMOVED : SoukActions.NOTE_NOT_YOURS;
            case SoukActions.SET_PAYOUT -> {
                c.state.setPayout(c.account, c.arg(0));
                c.note = SoukActions.NOTE_PAYOUT_SET;
            }
            case SoukActions.TAKE_DOWN -> takeDown(c);
            case SoukActions.MESSAGE -> {
                c.state.message(c.account, c.arg(0), c.number(1), c.arg(2), c.day());
                c.note = SoukActions.NOTE_MESSAGE_SENT;
            }
            case SoukActions.SET_PASSWORD -> setPassword(c);
            default -> {
            }
        }
    }

    private static void join(final Asked c) {
        final String name = c.arg(0).trim();
        if (c.arg(1).length() < SoukPayments.PIN_LEAST) {
            c.note = SoukActions.NOTE_SHORT_PASSWORD;
            return;
        }
        final Optional<WalletFiles.Wallet> wallet = c.localWallet(c.arg(2));
        if (wallet.isEmpty()) {
            c.note = SoukActions.NOTE_NO_PAYOUT;
            return;
        }
        final NetworkUuid mine = c.machine.networkUuid();
        final SoukSite.JoinResult made = c.state.join(name, SoukSessions.hash(c.site.id(), name, c.arg(1)),
                c.walletRef(wallet.get()), c.day(), mine != null && mine.equals(c.site.network()));
        c.note = switch (made) {
            case MADE -> SoukActions.NOTE_JOINED;
            case TAKEN -> SoukActions.NOTE_NAME_TAKEN;
            case BAD_NAME -> SoukActions.NOTE_BAD_NAME;
            case NO_PAYOUT -> SoukActions.NOTE_NO_PAYOUT;
            case ADMIN_ELSEWHERE -> SoukActions.NOTE_ADMIN_ELSEWHERE;
        };
        if (made == SoukSite.JoinResult.MADE) {
            c.account = c.state.account(name).name();
            c.token = SoukSessions.open(c.site.id(), c.account);
        }
    }

    private static void signIn(final Asked c) {
        final String name = c.arg(0).trim();
        if (!c.state.signIn(name, SoukSessions.hash(c.site.id(), name, c.arg(1)))) {
            c.note = SoukActions.NOTE_WRONG_PASSWORD;
            return;
        }
        c.account = c.state.account(name).name();
        c.token = SoukSessions.open(c.site.id(), c.account);
    }

    /* Opens the computer's Crypto Wallet on the payment for the listing, from one of the account's wallets here. */
    private static void pay(final Asked c) {
        final SoukSite.Listing listing = c.state.listing(c.number(0));
        if (listing == null || !listing.open()) {
            c.note = SoukActions.NOTE_SOLD_OUT;
            return;
        }
        if (listing.seller().equalsIgnoreCase(c.account)) {
            c.note = SoukActions.NOTE_NOT_YOURS;
            return;
        }
        if (listing.kind() == SoukSite.Kind.ITEM && !SoukDelivery.inStock(c.level, c.site, c.state, listing)) {
            c.note = SoukActions.NOTE_NOT_THERE;
            return;
        }
        final Optional<WalletFiles.Wallet> wallet = c.localWallet(c.arg(1));
        final SoukSite.Account account = c.state.account(c.account);
        if (wallet.isEmpty() || account == null || account.wallets().stream()
                .noneMatch(one -> one.address().equals(wallet.get().address()))) {
            c.note = SoukActions.NOTE_WALLET_NOT_HERE;
            return;
        }
        String deliverTo = "";
        if (listing.kind() == SoukSite.Kind.ITEM) {
            final List<SoukPayload.Deliver> ways = SoukViews.ways(c);
            final int way = c.number(2);
            if (way < 0 || way >= ways.size() || !ways.get(way).allowed()) {
                c.note = SoukActions.NOTE_CANNOT_DELIVER;
                return;
            }
            deliverTo = ways.get(way).terminal() ? SoukDelivery.TO_TERMINAL + ways.get(way).name()
                    : SoukDelivery.TO_NETWORK + c.machine.networkUuid().asString();
        }
        final long id = SoukPayments.open(new SoukPayments.Request(0L, c.site.id(), c.ask.urlHost(), listing.id(),
                c.account, wallet.get().path(), wallet.get().address(), listing.price(), deliverTo, c.ask.host(),
                c.now()));
        final long balance = TeracoinState.of(c.level.getServer()).chain().balance(wallet.get().address());
        final int held = switch (listing.kind()) {
            case ITEM -> SoukPayload.PayOpen.HELD_ITEMS;
            case FILE -> SoukPayload.PayOpen.HELD_NONE;
            case OTHER -> SoukPayload.PayOpen.HELD_CONFIRM;
        };
        final boolean coldkey = Coldkeys.names(wallet.get().path());
        PacketDistributor.sendToPlayer(c.player, new SoukPayload.PayOpen(c.ask.host(), id, wallet.get().path(),
                c.ask.urlHost(), c.ask.secure() ? SoukService.certificate(c.level.getServer(), c.site,
                c.ask.urlHost()) : "", listing.title(), listing.seller(), listing.place(), listing.price(),
                c.walletRef(wallet.get()).label(), balance, c.state.escrow(), held,
                coldkey || !WalletFiles.pinOf(c.files(), wallet.get().path()).isEmpty()));
        c.note = SoukActions.NOTE_PAYING;
    }

    private static void download(final Asked c) {
        final SoukSite.Order order = c.state.order(c.number(0));
        final SoukSite.Listing listing = order == null ? null : c.state.listing(order.listing());
        if (order == null || listing == null || order.kind() != SoukSite.Kind.FILE
                || !order.buyer().equalsIgnoreCase(c.account) || order.state() == SoukSite.OrderState.REFUNDED) {
            c.note = SoukActions.NOTE_NOT_YOURS;
            return;
        }
        final String written = SoukFiles.save(c.machine, c.files(), listing.fileName(), listing.file());
        c.note = written.isEmpty() ? SoukActions.NOTE_NO_FILE : SoukActions.NOTE_DOWNLOADED;
        c.noteText = written;
    }

    /* The admin's two buttons: a dispute decided, the site's fee set. */
    private static void admin(final Asked c) {
        if (!SoukSite.isAdmin(c.account)) {
            c.note = SoukActions.NOTE_ADMIN_ONLY;
            return;
        }
        if (c.ask.action() == SoukActions.SET_FEE) {
            c.state.setFee(c.number(0), c.state.feeAddress());
            c.note = SoukActions.NOTE_FEE_SET;
            return;
        }
        final boolean paySeller = "1".equals(c.arg(1));
        final List<SoukSite.Payout> paid = c.state.decide(c.number(0), paySeller);
        final SoukSite.Order order = c.state.order(c.number(0));
        if (paid.isEmpty() || order == null) {
            c.note = SoukActions.NOTE_NOT_YOURS;
            return;
        }
        // Who got what: the first payment is the seller's, or the buyer's own back.
        c.note = paySeller ? SoukActions.NOTE_DECIDED : SoukActions.NOTE_REFUNDED;
        c.noteText = Trc.money(paid.getFirst().amount()) + SoukActions.NOTE_PARTS
                + (paySeller ? order.seller() : order.buyer());
    }

    private static void addWallet(final Asked c) {
        final Optional<WalletFiles.Wallet> wallet = c.localWallet(c.arg(0));
        if (wallet.isEmpty()) {
            c.note = SoukActions.NOTE_WALLET_NOT_HERE;
            return;
        }
        c.state.addWallet(c.account, c.walletRef(wallet.get()));
        c.note = SoukActions.NOTE_WALLET_ADDED;
    }

    /*
     * Takes a listing down, its items sent back where they came from. While the site may not send them there the
     * listing stays up and the seller is told: closed, it would leave their items in the site's storage for good.
     */
    private static void takeDown(final Asked c) {
        final SoukSite.Listing listing = c.state.listing(c.number(0));
        if (listing != null && listing.seller().equalsIgnoreCase(c.account) && !listing.closed()
                && !canGoBack(c, listing)) {
            c.note = SoukActions.NOTE_CANNOT_RETURN;
            c.noteText = NetworkUuid.parse(listing.origin()).map(origin -> NetworkNames.of(c.level.getServer(), origin)
                    .orElse(ShortId.of(origin.asString()))).orElse("");
            return;
        }
        if (listing == null || !c.state.close(listing.id(), c.account)) {
            c.note = SoukActions.NOTE_NOT_YOURS;
            return;
        }
        if (listing.kind() == SoukSite.Kind.ITEM) {
            SoukDelivery.takenDown(c.level, c.site, listing);
        }
        c.note = SoukActions.NOTE_TAKEN_DOWN;
    }

    /* Whether what {@code listing} holds can leave the site for the network it was put up from, or need not. */
    private static boolean canGoBack(final Asked c, final SoukSite.Listing listing) {
        // Items still on their way in turn round by themselves, and a file or words have none to send.
        if (listing.kind() != SoukSite.Kind.ITEM || listing.arriving()) {
            return true;
        }
        final Optional<NetworkUuid> origin = NetworkUuid.parse(listing.origin());
        return origin.isEmpty() || SoukDelivery.maySend(c.level, c.site.network(), origin.get());
    }

    private static void setPassword(final Asked c) {
        if (c.arg(1).length() < SoukPayments.PIN_LEAST) {
            c.note = SoukActions.NOTE_SHORT_PASSWORD;
            return;
        }
        c.note = c.state.setPassword(c.account, SoukSessions.hash(c.site.id(), c.account, c.arg(0)),
                SoukSessions.hash(c.site.id(), c.account, c.arg(1))) ? SoukActions.NOTE_PASSWORD_SET
                : SoukActions.NOTE_WRONG_PASSWORD;
    }

    /**
     * One ask being answered: the world, the player, the computer asking, the ask, the site and its state, and what
     * the answer says so far: the account signed in and its session, and the note.
     */
    static final class Asked {

        final ServerLevel level;
        final ServerPlayer player;
        final IOsHost machine;
        final SoukPayload.Ask ask;
        final SoukService.Site site;
        final SoukSite state;
        String account = "";
        String token = "";
        int note = SoukActions.NOTE_NONE;
        String noteText = "";

        Asked(final ServerLevel level, final ServerPlayer player, final IOsHost machine, final SoukPayload.Ask ask,
              final SoukService.Site site, final SoukSite state) {
            this.level = level;
            this.player = player;
            this.machine = machine;
            this.ask = ask;
            this.site = site;
            this.state = state;
        }

        String arg(final int index) {
            return index < ask.args().size() ? ask.args().get(index) : "";
        }

        int number(final int index) {
            try {
                return Integer.parseInt(arg(index).trim());
            } catch (final NumberFormatException notANumber) {
                return -1;
            }
        }

        long price(final int index) {
            return Trc.parse(arg(index));
        }

        long now() {
            return level.getServer().overworld().getGameTime();
        }

        long day() {
            return level.getServer().overworld().getDayTime() / SoukTicks.DAY_TICKS;
        }

        SoukPath path() {
            return SoukPath.of(ask.target());
        }

        @Nullable
        FileService files() {
            return machine.services() == null ? null : machine.services().files();
        }

        /** The computer's wallet at {@code path}: a file of it, or a Coldkey in one of its USB ports. */
        Optional<WalletFiles.Wallet> localWallet(final String path) {
            final FileService files = files();
            return files == null || path.isBlank() ? Optional.empty()
                    : WalletPayloads.read(machine, files, path, TeracoinState.of(level.getServer()));
        }

        /** Every wallet on the computer. */
        List<WalletFiles.Wallet> localWallets() {
            final FileService files = files();
            return files == null ? List.of() : WalletPayloads.all(files, machine, TeracoinState.of(level.getServer()));
        }

        /** How the site keeps {@code wallet}: its address, its name, and where it is. */
        SoukSite.WalletRef walletRef(final WalletFiles.Wallet wallet) {
            final String file = wallet.file();
            final String label = file.endsWith(WalletFiles.EXTENSION)
                    ? file.substring(0, file.length() - WalletFiles.EXTENSION.length()) : file;
            final String where = Coldkeys.names(wallet.path()) ? SoukActions.WHERE_COLDKEY
                    : SoukActions.WHERE_COMPUTER + hostname();
            return new SoukSite.WalletRef(wallet.address(), label, where, false);
        }

        /** The name the computer goes by on its network. */
        String hostname() {
            final NetworkUuid network = machine.networkUuid();
            final NodeUuid node = machine.nodeUuid();
            if (network == null || node == null) {
                return machine.console() == null ? "" : machine.console().computerName();
            }
            return HostIndex.nodeOf(level, network, node).map(NetworkHosts.Host::hostname).orElse("");
        }

        /** The saved form of {@code key}, as the site keeps a listing's items. */
        String encode(final StorageKey key) {
            return SoukItems.encode(key, level.registryAccess());
        }

        /** The name the computer's network was given, or empty when it is on none. */
        String networkName() {
            final NetworkUuid mine = machine.networkUuid();
            return mine == null ? "" : NetworkNames.of(level.getServer(), mine).orElse("");
        }
    }
}
