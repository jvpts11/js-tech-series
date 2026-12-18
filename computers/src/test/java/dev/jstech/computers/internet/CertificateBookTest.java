/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CertificateBookTest {

    private static final CertificateBook.Authority ORES = new CertificateBook.Authority("Ores Network Root CA",
            "node", "srv-8c53c1", 288L);

    @Test
    void check_withNoAuthority_isSelfSigned() {
        assertEquals(CertificateBook.Verdict.SELF_SIGNED, CertificateBook.EMPTY.check("shop.oresnetwork.com", 290L));
    }

    @Test
    void check_findsAValidCertificateForEveryNameItCovers() {
        final CertificateBook book = issued(Certificate.Validity.DAYS_90, 290L, "shop.oresnetwork.com",
                "shop.ores.fed");

        assertEquals(CertificateBook.Verdict.VALID, book.check("SHOP.oresnetwork.com", 300L));
        assertEquals(CertificateBook.Verdict.VALID, book.check("shop.ores.fed", 300L));
        assertEquals(CertificateBook.Verdict.NO_NAME, book.check("board.oresnetwork.com", 300L));
    }

    @Test
    void check_saysACertificateRanOutOnItsLastDayAndOneWithNoLimitNever() {
        assertEquals(CertificateBook.Verdict.EXPIRED, issued(Certificate.Validity.DAYS_90, 290L,
                "shop.oresnetwork.com").check("shop.oresnetwork.com", 380L));
        assertEquals(CertificateBook.Verdict.VALID, issued(Certificate.Validity.DAYS_90, 290L,
                "shop.oresnetwork.com").check("shop.oresnetwork.com", 379L));
        assertEquals(CertificateBook.Verdict.VALID, issued(Certificate.Validity.NO_LIMIT, 290L,
                "status.oresnetwork.com").check("status.oresnetwork.com", 1_000_000L));
    }

    @Test
    void renewed_issuesItAgainFromTodayUnderANewSerial() {
        final CertificateBook book = issued(Certificate.Validity.DAYS_90, 201L, "mirror.oresnetwork.com")
                .renewed(1, 300L);

        final Certificate renewed = book.certificates().getFirst();
        assertEquals(2, renewed.serial());
        assertEquals(300L, renewed.issued());
        assertEquals(390L, renewed.expires());
        assertEquals(CertificateBook.Verdict.VALID, book.check("mirror.oresnetwork.com", 300L));
    }

    @Test
    void revoked_endsACertificateEvenWithNoLimit() {
        final CertificateBook book = issued(Certificate.Validity.NO_LIMIT, 290L, "status.oresnetwork.com")
                .revoked(1);

        assertEquals(CertificateBook.Verdict.REVOKED, book.check("status.oresnetwork.com", 291L));
        assertEquals(Certificate.State.REVOKED, book.certificates().getFirst().state(291L));
    }

    @Test
    void issued_refusesPastTheMostAnAuthorityKeeps() {
        CertificateBook book = CertificateBook.EMPTY.withAuthority(ORES);
        for (int i = 0; i < CertificateBook.MOST_CERTIFICATES; i++) {
            book = book.issued(List.of("n" + i + ".ores.com"), Certificate.Validity.DAYS_90, 1L).orElseThrow();
        }

        assertTrue(book.issued(List.of("one.more.com"), Certificate.Validity.DAYS_90, 1L).isEmpty());
    }

    @Test
    void rootCertificate_readsBackWhatItWrote() {
        final String text = RootCertificates.text("4d2c-network", "Ores Network Root CA");

        assertTrue(text.startsWith("-----BEGIN CERTIFICATE-----"));
        assertEquals(Optional.of(new RootCertificates.Root("4d2c-network", "Ores Network Root CA")),
                RootCertificates.read("downloaded:\n" + text));
        assertTrue(RootCertificates.read("not a certificate").isEmpty());
        assertEquals("ores-network-root-ca.crt", RootCertificates.fileName("Ores Network Root CA"));
    }

    @Test
    void headers_addTheHostAndTheLengthUnlessGiven() {
        assertEquals(List.of("Host: shop", "Accept: */*", "Content-Length: 2"),
                HttpHeaders.withHost(List.of("Accept: */*"), "shop", "{}"));
        assertEquals(List.of("host: other"), HttpHeaders.withHost(List.of("host: other"), "shop", ""));
    }

    private static CertificateBook issued(final Certificate.Validity validity, final long today,
                                          final String... names) {
        return CertificateBook.EMPTY.withAuthority(ORES).issued(List.of(names), validity, today).orElseThrow();
    }
}
