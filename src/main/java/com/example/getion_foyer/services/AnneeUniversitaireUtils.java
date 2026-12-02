package com.example.getion_foyer.services;

import java.util.Calendar;
import java.util.Date;

final class AnneeUniversitaireUtils {
    private AnneeUniversitaireUtils() {
    }

    static Date debutAnneeUniversitaireActuelle() {
        Calendar calendar = Calendar.getInstance();
        if (calendar.get(Calendar.MONTH) < Calendar.SEPTEMBER) {
            calendar.add(Calendar.YEAR, -1);
        }
        calendar.set(Calendar.MONTH, Calendar.SEPTEMBER);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    static Date finAnneeUniversitaireActuelle() {
        Calendar calendar = Calendar.getInstance();
        if (calendar.get(Calendar.MONTH) >= Calendar.SEPTEMBER) {
            calendar.add(Calendar.YEAR, 1);
        }
        calendar.set(Calendar.MONTH, Calendar.AUGUST);
        calendar.set(Calendar.DAY_OF_MONTH, 31);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }

    static String identifiantAnneeUniversitaireActuelle() {
        Calendar calendar = Calendar.getInstance();
        int anneeDebut = calendar.get(Calendar.YEAR);
        if (calendar.get(Calendar.MONTH) < Calendar.SEPTEMBER) {
            anneeDebut--;
        }
        return anneeDebut + "-" + (anneeDebut + 1);
    }
}
