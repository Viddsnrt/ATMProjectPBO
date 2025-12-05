/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package util;

import java.time.LocalDate;


public class DateUtil {
    public static boolean isSameDay(LocalDate d1, LocalDate d2) {
        return d1 != null && d2 != null && d1.isEqual(d2);
    }
}