package com.example.cs_path_draft.cv;

import android.content.Context;
import android.net.Uri;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;

import java.io.IOException;
import java.io.InputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CvTextExtractor {

    public String extractPdfText(Context context, Uri pdfUri) throws IOException {
        PDFBoxResourceLoader.init(context.getApplicationContext());

        try (InputStream inputStream = context.getContentResolver().openInputStream(pdfUri)) {
            if (inputStream == null){
                throw new IOException("Cannot open PDF file");
            }

            try (PDDocument document = PDDocument.load(inputStream)){
                PDFTextStripper stripper = new PDFTextStripper();

                return stripper.getText(document);
            }
        }
    }

}
