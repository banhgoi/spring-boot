package com.convert.htmltopdf.threadpdf;

import com.convert.htmltopdf.convert.HtmlToPdf;
import com.convert.htmltopdf.country.SearchCountry;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.tool.xml.XMLWorkerHelper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.util.FileCopyUtils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class ThreadConvert implements Runnable{
    private String htmlContent;

    private byte[] data;


    public ThreadConvert(String htmlContent, ZipOutputStream zip, String fileName) {
        this.htmlContent = htmlContent;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }

    @Override
    public void run() {
        if (!htmlContent.isEmpty()) {
            try {
                this.data = convertHTMLToPdf(htmlContent);

            } catch (DocumentException e) {
                throw new RuntimeException(e);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public byte[] convertHTMLToPdf(String htmlContent) throws DocumentException, IOException {
        Document document = new Document();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        PdfWriter writer = PdfWriter.getInstance(document, byteArrayOutputStream);
        document.open();
        StringReader stringReader = new StringReader(htmlContent);
        XMLWorkerHelper.getInstance().parseXHtml(writer, document, stringReader);

        document.close();

// Get the PDF content as a byte array
        byte[] pdfBytes = byteArrayOutputStream.toByteArray();
        return pdfBytes;
    }
    private void addToZip(ZipOutputStream zipOutputStream, String path, String htmlContent) throws IOException, DocumentException {
        byte[] data = convertHTMLToPdf(htmlContent);
        ZipEntry zipEntry = new ZipEntry(path);
        zipOutputStream.putNextEntry(zipEntry);
        zipOutputStream.write(data);
        zipOutputStream.closeEntry();
    }


}
