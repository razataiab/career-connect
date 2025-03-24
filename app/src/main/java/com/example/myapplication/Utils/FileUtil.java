package com.example.myapplication.Utils;

import android.content.Context;
import android.os.Environment;
import android.widget.Toast;
import com.example.myapplication.Model.Company;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

/**
 * Utility class for file operations.
 * Provides methods to download company details to a text file.
 */
public class FileUtil {
    /**
     * Downloads the details of a company to a text file in the downloads directory.
     *
     * @param context The application context.
     * @param company The company whose details to download.
     */
    public static void downloadCompanyDetails(Context context, Company company) {
        String fileName = company.getName() + ".txt";
        String content = "Company Name: " + company.getName() + "\n" +
                "Description: " + company.getDescription() + "\n" +
                "Field: " + company.getField() + "\n" +
                "Headquarters: " + company.getHeadquarters() + "\n" +
                "Founded: " + company.getFounded() + "\n" +
                "Employees: " + company.getEmployees() + "\n" +
                "Brief: " + company.getBrief() + "\n" +
                "History: " + company.getHistory() + "\n" +
                "Company Functions: " + company.getCompanyFunctions() + "\n" +
                "Website: " + company.getWebsite();

        try {
            File downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (downloadsDir == null) {
                downloadsDir = context.getFilesDir();
            }
            File file = new File(downloadsDir, fileName);
            FileWriter writer = new FileWriter(file);
            writer.write(content);
            writer.close();
            Toast.makeText(context, "Company details downloaded to " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Toast.makeText(context, "Error downloading company details", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}