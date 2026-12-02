package gestaomateriais.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Funções auxiliares de formatação (moeda, datas, percentagens). */
public final class Formato {
    private static final Locale PT = Locale.forLanguageTag("pt-MZ");
    public static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Formato() { }

    public static String moeda(double v) { return String.format(PT, "%,.2f MT", v); }
    public static String numero(double v) { return String.format(PT, "%.2f", v); }
    public static String percentagem(double v) { return String.format(PT, "%.1f%%", v); }
    public static String data(LocalDate d) { return d == null ? "-" : d.format(DATA); }

    /** Barra de progresso em texto, ex.: [#####-----] */
    public static String barra(double pct) {
        int cheios = (int) Math.round(Math.max(0, Math.min(100, pct)) / 5.0);
        return "[" + "#".repeat(cheios) + "-".repeat(20 - cheios) + "]";
    }
}
