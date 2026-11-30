package com.ecommerce.utils;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ScreenshotUtil {

    private static final String DIR = "target/screenshots";

    private ScreenshotUtil() {
    }

    /** Saves a PNG under target/screenshots and returns its path, or null if capture failed. */
    public static String capture(WebDriver driver, String testName) {
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            File dest = new File(DIR, testName + "_" + stamp + ".png");
            FileUtils.copyFile(src, dest);
            return dest.getAbsolutePath();
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }
}
