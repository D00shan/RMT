package common.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DomainTest {
    private static final LocalDateTime START = LocalDateTime.of(2027, 4, 18, 9, 0);
    private static final Email EMAIL = new Email("ana@example.org");

    public static void main(String[] args) {
        if (!DomainTest.class.desiredAssertionStatus()) {
            throw new AssertionError("Run with -ea or use Gradle :common:test");
        }
        vrednosti();
        startnina("1904009", 17, false);
        startnina("1804009", 18, true);
        startnina("1904956", 70, true);
        startnina("1804956", 71, false);
        rok();
        validacija();
    }

    private static void vrednosti() {
        JMBG broj = new JMBG("0101999123456");
        JMBG isti = new JMBG("0101999123456");
        assert broj.toString().equals("0101999123456");
        assert broj.equals(isti) && broj.hashCode() == isti.hashCode();
        assert !broj.equals(new JMBG("0101999123457"));
        assert broj.getRodjendan().equals(LocalDate.of(1999, 1, 1));
        assert new JMBG("2902000123456").getRodjendan().equals(LocalDate.of(2000, 2, 29));
        for (String brojJmbg : new String[]{null, "010199912345", "010199912345x",
                "3104000123456", "2902900123456", "2902001123456", "0113000123456"}) {
            odbij(() -> new JMBG(brojJmbg));
        }

        Email istiEmail = new Email("ana@example.org");
        assert EMAIL.equals(istiEmail) && EMAIL.hashCode() == istiEmail.hashCode();
        assert !EMAIL.equals(new Email("iva@example.org"));
        assert EMAIL.toString().equals("ana@example.org");
        odbij(() -> new Email("ana@"));
    }

    private static void startnina(String datum, int starost, boolean placa) {
        Trka trka = new Trka(20, START, "Maraton", null);
        Gradjanin osoba = new Gradjanin(new JMBG(datum + "123456"), "Ana", "Ivić");
        Korisnik korisnik = new Korisnik(null, "ana", "test", EMAIL, osoba);
        LocalDateTime prijava = START.minusDays(30);

        assert osoba.getStarost(START) == starost;
        assert new AnonimnaPrijava(null, null, Velicina.M, prijava, trka, EMAIL, osoba).getStartnina() == placa;
        for (StartPaket paket : StartPaket.values()) {
            assert new RegistrovanaPrijava(null, 1, Velicina.M, prijava, trka, paket, korisnik).getStartnina() == placa;
        }
    }

    private static void rok() {
        Trka trka = new Trka(1, START, "Maraton", null);
        Gradjanin osoba = new Gradjanin(new JMBG("0101999123456"), "Ana", "Ivić");
        LocalDateTime rok = START.minusHours(48);
        Prijava prijava = new AnonimnaPrijava(null, null, Velicina.S, rok, trka, EMAIL, osoba);

        assert trka.isPrijavaOtvorena(rok.minusNanos(1));
        assert trka.isPrijavaOtvorena(rok);
        assert prijava.getStatus(rok) == StatusPrijave.U_OBRADI;
        assert !trka.isPrijavaOtvorena(rok.plusNanos(1));
        assert prijava.getStatus(rok.plusNanos(1)) == StatusPrijave.ZAKLJUCANA;
        assert prijava.getStatus(START.minusNanos(1)) == StatusPrijave.ZAKLJUCANA;
        assert !trka.isPrijavaOtvorena(START);
        assert prijava.getStatus(START) == StatusPrijave.ZAVRSENA;
        assert prijava.getStatus(START.plusDays(1)) == StatusPrijave.ZAVRSENA;
        odbij(() -> prijava.setStartniBroj(0));
    }

    private static void validacija() {
        Trka trka = new Trka(1, START, "Maraton", null);
        for (Integer mesta : new Integer[]{null, 0, -1}) {
            odbij(() -> new Trka(mesta, START, "Maraton", null));
            odbij(() -> trka.setMaxMesta(mesta));
        }
        assert trka.getMaxMesta() == 1;
        odbij(() -> trka.setNaziv("  "));
        odbij(() -> new Gradjanin(new JMBG("0101999123456"), "", "Ivić"));
    }

    private static void odbij(Runnable radnja) {
        try {
            radnja.run();
            throw new AssertionError("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Invalid input was rejected.
        }
    }
}
