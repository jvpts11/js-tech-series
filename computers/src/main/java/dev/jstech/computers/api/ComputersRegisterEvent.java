/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api;

import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.api.language.LanguageRegistry;
import dev.jstech.computers.api.ai.IDatasetType;
import dev.jstech.computers.api.ai.IModelType;
import dev.jstech.computers.api.ai.LanguageModelDef;
import dev.jstech.computers.api.chain.ChipDef;
import dev.jstech.computers.api.chain.FilmFamily;
import dev.jstech.computers.api.chain.MouldFamily;
import dev.jstech.computers.api.machine.FileKindDef;
import dev.jstech.computers.api.machine.IProgramWork;
import dev.jstech.computers.api.machine.OwnComputers;
import dev.jstech.computers.api.machine.SystemMoment;
import dev.jstech.computers.api.network.INetworkTable;
import dev.jstech.computers.api.network.NetworkResourceDef;
import dev.jstech.computers.api.network.Networks;
import dev.jstech.computers.api.planner.IExplainNode;
import dev.jstech.computers.api.planner.IPlannerOperator;
import dev.jstech.computers.api.planner.IPlannerRule;
import dev.jstech.computers.api.planner.IPlannerStatistic;
import dev.jstech.computers.api.portable.PhoneAppDef;
import dev.jstech.computers.api.shell.IShellCommand;
import dev.jstech.computers.api.web.IProgramSite;
import dev.jstech.computers.audio.BroughtSounds;
import dev.jstech.computers.block.SmallComputerBlock;
import dev.jstech.computers.engine.EngineDef;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.engine.nextgre.RuledEngine;
import dev.jstech.computers.hardware.CaseFanSpec;
import dev.jstech.computers.hardware.ComputerDef;
import dev.jstech.computers.hardware.CoolerSpec;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.ExpansionCardKind;
import dev.jstech.computers.hardware.FormFactor;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.hardware.IsaSpec;
import dev.jstech.computers.hardware.IsaTranslator;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.PcieGeneration;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.QpuSpec;
import dev.jstech.computers.hardware.RamGeneration;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.machine.BroughtWork;
import dev.jstech.computers.machine.IqlStateTables;
import dev.jstech.computers.mirror.MirrorRepositories;
import dev.jstech.computers.neural.SpokenModels;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.KernelDef;
import dev.jstech.computers.os.OperatingSpaceDef;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.fs.BroughtFileKinds;
import dev.jstech.computers.os.media.EraMedia;
import dev.jstech.computers.portable.app.BroughtPhoneApps;
import dev.jstech.computers.program.cli.AddonShellCommand;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.computers.storage.BroughtResources;
import dev.jstech.core.audio.SoundCue;
import dev.jstech.core.jstechseries.network.StateTable;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * The one moment anything may be added to what the computers know.
 *
 * <p>Fired once on the mod bus while the game loads, after every mod has been built and before anything
 * has run. Listening for it is how an addon brings a language, a kind of machine, a kernel, an operating
 * system, a program or a desktop; there is no other way in, because after the loading is done every one of
 * these is closed and refuses to change.
 *
 * <p>What a program can call is not here, and that is deliberate. A call is part of what the language
 * means, and a listing built on one machine runs on every machine of its line only because the same
 * listing means the same thing everywhere. A mod brings a language of its own, or a machine of its own,
 * and both keep that true.
 */
public final class ComputersRegisterEvent extends Event implements IModBusEvent {

    /**
     * The languages the computers of a world can be programmed in: a player writes a program in one and a machine
     * runs it.
     *
     * <p>A language claims the file extensions it writes and the ones it runs. One already claimed is refused, and
     * so is one the machines keep for themselves, such as that of the listings they run (the assembly a compiler of
     * the series turns a program into). A language under an id already taken replaces the one before it, so an
     * addon can improve a language in place, and the log says so.
     */
    public LanguageRegistry languages() {
        return JsComputersApi.languages();
    }

    /** Adds an instruction set architecture, a kind of machine that programs can then be built for. */
    public void isa(final IsaSpec isa) {
        JsComputersApi.registerIsa(isa);
    }

    /**
     * Adds a translator, which runs the programs built for one instruction set on a processor of another, slower,
     * on the systems that carry it ({@link OsDef#withTranslators}).
     */
    public void translator(final IsaTranslator translator) {
        JsComputersApi.registerTranslator(translator);
    }

    /** Adds a kernel, which an operating system then names as the one it is built on. */
    public void kernel(final KernelDef kernel) {
        JsComputersApi.registerKernel(kernel);
    }

    /** Adds an operating system, which can then be installed on a computer that can hold it. */
    public void operatingSystem(final OsDef os) {
        JsComputersApi.registerOperatingSystem(os);
    }

    /**
     * Adds a program, which can then be installed on an operating system that runs it. A desktop knows a program by the
     * path of its id alone, so that path is one no other program has, and at most 32 letters long.
     */
    public void program(final ProgramSpec program) {
        JsComputersApi.registerProgram(program);
    }

    /**
     * Says a program can open a file of any kind.
     *
     * <p>Open with then offers it for files the computers have no program for, and among the others for a
     * text file. Its desktop app is handed the file the way the Editor is.
     *
     * @param programId the program's id path, as it was registered
     */
    public void fileOpener(final String programId) {
        JsComputersApi.registerFileOpener(programId);
    }

    /**
     * Says the windows of a program draw through a surface, which holds video memory on the machine while they are
     * open. The server counts that memory, so this is said here, on both sides, and not only in client setup.
     *
     * @param programId the program's id, as it was registered
     */
    public void graphicsProgram(final ResourceLocation programId) {
        JsComputersApi.registerGraphicsProgram(programId);
    }

    /** Adds a desktop, which a Linux computer installs as a package or an operating system bundles. */
    public void desktop(final DesktopEnvironmentDef desktop) {
        JsComputersApi.registerDesktop(desktop);
    }

    /**
     * Adds an operating space, which a network system installs as a package.
     *
     * <p>Name it here and register the screen that draws it from your client setup. A space named with no
     * screen behind it leaves the machine at its prompt, which is what a machine with no space is.
     */
    public void operatingSpace(final OperatingSpaceDef space) {
        JsComputersApi.registerSpace(space);
    }

    /**
     * Adds a Network Operations Engine, which a Mainframe can then install and run to plan its network's work.
     *
     * <p>Register its package as a program too, the way any software is; this says what that package installs.
     */
    public void engine(final EngineDef engine) {
        JsComputersApi.registerEngine(engine);
    }

    /**
     * Adds an engine that plans its network's crafts its own way: the plans a craft could run on are made and timed
     * for it, and {@code planner} says what each costs by its lights, or sets it aside; the cheapest left runs. The
     * planner's plans show wherever a craft is previewed.
     */
    @ApiStatus.Experimental
    public void engine(final EngineDef engine, final IPlannerRule planner) {
        NetworkEngines.register(new RuledEngine(engine, planner));
    }

    /** Adds a rule to the planner of the engines that take extensions. */
    public void plannerRule(final IPlannerRule rule) {
        JsComputersApi.registerPlannerRule(rule);
    }

    /** Adds a hint to the dialect of the engines that take extensions. */
    public void plannerOperator(final IPlannerOperator operator) {
        JsComputersApi.registerPlannerOperator(operator);
    }

    /** Adds a statistic to the planner of the engines that take extensions. */
    public void plannerStatistic(final IPlannerStatistic statistic) {
        JsComputersApi.registerPlannerStatistic(statistic);
    }

    /** Adds a kind of dataset a TRAIN teaches models on (computers/docs/design/ai.md). */
    @ApiStatus.Experimental
    public void datasetType(final IDatasetType type) {
        JsComputersApi.registerDatasetType(type);
    }

    /** Adds a kind of model, trained on the add-on's own kinds of dataset. */
    @ApiStatus.Experimental
    public void modelType(final IModelType type) {
        JsComputersApi.registerModelType(type);
    }

    /** Adds a language model, which a machine of the network loads and conversations are held with. */
    @ApiStatus.Experimental
    public void languageModel(final LanguageModelDef model) {
        SpokenModels.declare(model);
    }

    /** Adds notes the planners of the engines that take extensions show under a plan's steps. */
    public void explainNode(final IExplainNode node) {
        JsComputersApi.registerExplainNode(node);
    }

    /**
     * Adds a kind of component for Σ# programs to put in their windows, named in your mod's namespace.
     *
     * <p>Register what draws it from your client setup, through {@code ComponentRenderers}; a player without your
     * mod sees a placeholder in its place.
     */
    public void componentKind(final ComponentKind kind) {
        JsComputersApi.registerComponentKind(kind);
    }

    /**
     * Makes {@code item} a processor of that sheet: an item of your mod's is a part because this says so, and then
     * seats in the boards whose socket and era it shares, as this mod's own processors do.
     */
    public void processor(final ItemLike item, final CpuSpec spec) {
        JsComputersApi.registerProcessor(item, spec);
    }

    /** Makes {@code item} a graphics card of that sheet, which seats in a slot of its bus's family. */
    public void graphicsCard(final ItemLike item, final GpuSpec spec) {
        JsComputersApi.registerGraphicsCard(item, spec);
    }

    /**
     * Makes {@code item} a memory module of that sheet, which seats in the boards of its era that take its
     * generation.
     */
    public void memory(final ItemLike item, final RamSpec spec) {
        JsComputersApi.registerMemory(item, spec);
    }

    /** Makes {@code item} a disk of that sheet. */
    public void disk(final ItemLike item, final DiskSpec spec) {
        JsComputersApi.registerDisk(item, spec);
    }

    /** Makes {@code item} a motherboard of that sheet, which seats in the cases of its era that take its form. */
    public void motherboard(final ItemLike item, final MotherboardSpec spec) {
        JsComputersApi.registerMotherboard(item, spec);
    }

    /**
     * Makes {@code item} a power supply of that sheet. A supply goes in any computer of any era; {@code soldIn} is
     * the era it is shown with.
     */
    public void powerSupply(final ItemLike item, final PsuSpec spec, final Era soldIn) {
        JsComputersApi.registerPowerSupply(item, spec, soldIn);
    }

    /**
     * Makes {@code item} an expansion card of that sheet: one of this mod's kinds, or one of your own
     * ({@link #cardKind}), which your mod finds in a build by its kind. {@code era} is the era it is shown with, or
     * null for a card every era shares.
     */
    public void expansionCard(final ItemLike item, final IExpansionCardSpec spec, final @Nullable Era era) {
        JsComputersApi.registerExpansionCard(item, spec, era);
    }

    /**
     * Makes {@code item} a processor's cooler of that sheet, which seats over a processor in the cases of its era and
     * later; a water cooler's radiator takes two of the case's fan seats besides.
     */
    public void cooler(final ItemLike item, final CoolerSpec spec) {
        JsComputersApi.registerCooler(item, spec);
    }

    /** Makes {@code item} a case fan of that sheet, which seats in a fan seat of the cases of its era and later. */
    public void caseFan(final ItemLike item, final CaseFanSpec spec) {
        JsComputersApi.registerCaseFan(item, spec);
    }

    /**
     * Has the Injection Moulders cut {@code tool} on a Mould Blank: the lithography program lists it as {@code name}
     * with the others of its {@code family}, and a Vintage one is on the moulder's own Pantograph tab. As many as you
     * bring are listed. {@code part} is what is shaped in it, by a moulding recipe your mod brings as data, or null for
     * a board jig, which shapes nothing.
     */
    @ApiStatus.Experimental
    public void mould(final ItemLike tool, final @Nullable ItemLike part, final MouldFamily family, final Era era,
                      final Text name) {
        JsComputersApi.registerMould(tool, part, family, era, name);
    }

    /**
     * Makes a chip of yours on the chain, as this mod's processors and graphics chips are: the Lithography Station of
     * its era writes its mask, and each of its wafers says which machine it goes to next. The steps' recipes are data
     * your mod brings.
     */
    @ApiStatus.Experimental
    public void chip(final ChipDef chip) {
        JsComputersApi.registerChip(chip);
    }

    /**
     * Has the printers print {@code film} on a Blank Film, from the lithography program: the Layout of a Vintage chip,
     * which its Lithography Station writes a mask from, or a board's phototool. {@code name} is what the program calls
     * it.
     */
    @ApiStatus.Experimental
    public void film(final ItemLike film, final FilmFamily family, final Text name) {
        JsComputersApi.registerFilm(film, family, name);
    }

    /** Makes {@code item} a quantum processor module of that sheet, set in a quantum computer's chandelier. */
    @ApiStatus.Experimental
    public void quantumModule(final ItemLike item, final QpuSpec spec) {
        JsComputersApi.registerQuantumModule(item, spec);
    }

    /** Adds a generation of memory, which your modules are made in and your boards take. */
    public void memoryGeneration(final RamGeneration generation) {
        JsComputersApi.registerMemoryGeneration(generation);
    }

    /** Adds a generation of expansion slot, which your cards are made for and your boards offer. */
    public void slotGeneration(final PcieGeneration generation) {
        JsComputersApi.registerSlotGeneration(generation);
    }

    /** Adds a form factor of motherboard, which your boards are made in and your computers' cases take. */
    public void formFactor(final FormFactor formFactor) {
        JsComputersApi.registerFormFactor(formFactor);
    }

    /** Adds a kind of expansion card, which your cards are and your mod finds them by. */
    public void cardKind(final ExpansionCardKind kind) {
        JsComputersApi.registerCardKind(kind);
    }

    /**
     * Says what the software of your era ships on: its systems, its programs and its services. An era that says
     * nothing ships on what the era before it does.
     */
    public void eraMedia(final Era era, final EraMedia media) {
        JsComputersApi.registerEraMedia(era, media);
    }

    /**
     * Makes {@code block} a computer of that entry: a block of your mod's is a computer because this says so, and
     * reads from the entry the boards its case takes, the machine it is and the parts it counts. A small computer of
     * yours in one of the cases this mod ships is started with {@link OwnComputers#block}, and {@link #ownComputer}
     * says all of this for it.
     */
    public void computer(final Block block, final ComputerDef computer) {
        JsComputersApi.registerComputer(block, computer);
    }

    /**
     * Makes {@code block}, one started with {@link OwnComputers#block}, the computer it was started as.
     *
     * @throws IllegalArgumentException when it is a block made some other way
     */
    @ApiStatus.Experimental
    public void ownComputer(final Block block) {
        if (!(block instanceof SmallComputerBlock own)) {
            throw new IllegalArgumentException("not a computer started with OwnComputers.block: " + block);
        }
        JsComputersApi.registerComputer(block, OwnComputers.definition(own.own()));
    }

    /** Makes {@code item}, a {@link ServerItem} of your mod's, a server built in that chassis. */
    public void server(final ItemLike item, final RackChassis chassis) {
        JsComputersApi.registerServer(item, chassis);
    }

    /** Adds a machine, which your computers are and your programs are made for. */
    public void machine(final HostScope machine) {
        JsComputersApi.registerMachine(machine);
    }

    /** Adds a command to the prompts of the computers its scope names. */
    @ApiStatus.Experimental
    public void shellCommand(final IShellCommand command) {
        CliCommands.register(new AddonShellCommand(command));
    }

    /**
     * Says what the program registered under {@code program} does on every computer that has it, its window open or not.
     */
    @ApiStatus.Experimental
    public void work(final ResourceLocation program, final IProgramWork work) {
        BroughtWork.work(program, work);
    }

    /** Says what website the program registered under {@code program} keeps on every computer that has it. */
    @ApiStatus.Experimental
    public void site(final ResourceLocation program, final IProgramSite site) {
        BroughtWork.site(program, site);
    }

    /** Adds a kind of file, known by its extension, with its name, its icon and the programs that open it. */
    @ApiStatus.Experimental
    public void fileKind(final FileKindDef kind) {
        BroughtFileKinds.declare(kind);
    }

    /** Adds something a network can store and move that is neither an item nor a fluid. */
    @ApiStatus.Experimental
    public void resource(final NetworkResourceDef resource) {
        BroughtResources.declare(resource);
    }

    /** Adds an architecture models are built on, under a name with your mod's id in it: {@code mymod:perceiver}. */
    @ApiStatus.Experimental
    public void architecture(final Architecture architecture) {
        Architecture.declare(architecture);
    }

    /** Adds an app to the stores of the phones, the tablets and the pocket computers. */
    @ApiStatus.Experimental
    public void phoneApp(final PhoneAppDef app) {
        BroughtPhoneApps.declare(app);
    }

    /**
     * Has your system, or your desktop, play {@code cue} at {@code moment}; a desktop's comes before its system's, and
     * one that says nothing plays what the systems of this mod play.
     */
    @ApiStatus.Experimental
    public void systemSound(final ResourceLocation of, final SystemMoment moment, final SoundCue cue) {
        BroughtSounds.declare(of, moment.sound(), cue);
    }

    /**
     * Gives your system a repository of its own on the network's mirrors, in the folder {@code folder} and called
     * {@code name}, rather than the one of the package manager it uses.
     */
    @ApiStatus.Experimental
    public void mirrorRepository(final ResourceLocation system, final String folder, final String name) {
        MirrorRepositories.declare(system, folder, name);
    }

    /** Has the rows of {@code table}, declared with J's Core's {@code StateTables}, come from {@code rows}. */
    @ApiStatus.Experimental
    public void table(final StateTable table, final INetworkTable rows) {
        IqlStateTables.rowsFrom(table, (level, network) -> Networks.of(level, network).map(rows::rows)
                .orElse(List.of()));
    }
}
