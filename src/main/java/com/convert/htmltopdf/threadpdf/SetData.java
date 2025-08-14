package com.convert.htmltopdf.threadpdf;

import com.convert.htmltopdf.convert.HtmlToPdf;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@RestController
@RequestMapping("test")
public class SetData {
    @GetMapping("")
    public ResponseEntity<?> testabc() {
        try {
            ByteArrayOutputStream zipOutputStream = new ByteArrayOutputStream();
            ZipOutputStream zip = new ZipOutputStream(zipOutputStream);

            ExecutorService executorService = Executors.newFixedThreadPool(3); // Đổi số luồng tại đây

            List<ThreadConvert> threadList = new ArrayList<>();
            List<ByteArrayOutputStream> listZip = new ArrayList<>();
            HtmlToPdf html = new HtmlToPdf();
            for (int i = 1; i < 4; i++) {
                String htmlPath = "static/HAVP.html"; // Đổi đường dẫn HTML tại đây
                htmlPath = html.readContentFromFile(htmlPath);
                String pdfFileName = "folder1/data-a" + i + ".pdf";

                // Tạo một đối tượng ZipOutputStream riêng cho từng luồng
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                ZipOutputStream zipOutput = new ZipOutputStream(byteArrayOutputStream);

                ThreadConvert threadConvert = new ThreadConvert(htmlPath, zipOutput, pdfFileName);
                threadList.add(threadConvert);
                executorService.execute(threadConvert);
                listZip.add(byteArrayOutputStream);
            }

            // Đợi cho tất cả các luồng hoàn thành
            executorService.shutdown();
            executorService.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
            int l = 0;
            for (ByteArrayOutputStream data : listZip){
                zip.putNextEntry(new ZipEntry("folder/data"+l+".pdf"));
                zip.write(data.toByteArray());
                zip.closeEntry();
                l++;
            }
            // Đóng tệp ZIP
            zip.close();

            // Tạo tên tệp ZIP và trả về cho người dùng
            String zipFileName = "test.zip";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.add("Content-Disposition", "attachment; filename=" + zipFileName);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(new ByteArrayResource(zipOutputStream.toByteArray()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok("hello");
        }
    }
}
