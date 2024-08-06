package com.example.shop.controller;


import com.example.shop.model.ContentEntity;
import com.example.shop.repository.ContentRepository;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.tool.xml.XMLWorkerHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringReader;

@Controller
public class HomeController {
    @Autowired
    private ContentRepository contentRepository;

    @PostMapping("/saveContent")
    @ResponseBody
    public ResponseEntity<String> saveContent(@RequestParam("content") String content) {
        ContentEntity contentEntity = new ContentEntity();
        contentEntity.setContent(content);
        contentRepository.save(contentEntity);
        return ResponseEntity.ok("Content saved successfully");
    }
    @GetMapping("/")
    public String showEditor(Model model) {
        model.addAttribute("content", new ContentEntity());
        return "editor";
    }

    @GetMapping("/downloadPdf/{id}")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) throws DocumentException, IOException {
        ContentEntity contentEntity = contentRepository.findById(id).orElseThrow(() -> new RuntimeException("Content not found"));
        String htmlContent = contentEntity.getContent();
        byte[] pdfContent = convertHTMLToPdf(htmlContent);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("filename", "document.pdf");

        return new ResponseEntity<>(pdfContent, headers, HttpStatus.OK);
    }

    private byte[] generatePdfFromHtml(String htmlContent) {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try {
            ITextRenderer renderer = new ITextRenderer();
            renderer.setDocumentFromString("<html><head><style>body { font-family: Arial, sans-serif; }</style></head><body>" + htmlContent + "</body></html>");
            renderer.layout();
            renderer.createPDF(outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public byte[] convertHTMLToPdf(String htmlContent) throws com.itextpdf.text.DocumentException, IOException {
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
}
