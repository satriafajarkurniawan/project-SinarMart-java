package gui;

import java.text.NumberFormat;
import java.util.Locale;

public final class FormatUang {

    private static final NumberFormat FORMAT
            = NumberFormat.getInstance(new Locale("id", "ID"));

    static {
        FORMAT.setMaximumFractionDigits(0);
        FORMAT.setMinimumFractionDigits(0);
    }

    private FormatUang() {
    }

    public static String rupiah(double nilai) {
        return "Rp" + FORMAT.format(nilai);
    }

    public static String angka(double nilai) {
        return FORMAT.format(nilai);
    }
}
