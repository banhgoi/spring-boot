package com.convert.htmltopdf.threadpdf;

import com.convert.htmltopdf.convert.HtmlToPdf;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.tool.xml.XMLWorkerHelper;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static com.convert.htmltopdf.convert.HtmlToPdf.deleteTempDir;

@RestController
@RequestMapping("api")
public class TestThread {
    @GetMapping("down")
    public ResponseEntity<?> okeee() {
        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory(UUID.randomUUID().toString());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try {
            ByteArrayOutputStream zipOutputStream = new ByteArrayOutputStream();
            ZipOutputStream zip = new ZipOutputStream(zipOutputStream);

            ExecutorService executorService = Executors.newFixedThreadPool(3); // Số luồng cần thiết
            List<Callable<Map<String, Object>>> tasks = new ArrayList<>();
            List<Map<String, Object>> pdfDataList = new ArrayList<>();
            HtmlToPdf html = new HtmlToPdf();


            for (int i = 0; i < 3; i++) {

                    String pdfFileName = "folder1"+i;
                    Path imagesDir = tempDir.resolve(pdfFileName);
                    Files.createDirectories(imagesDir);
                    Path finalImage = imagesDir;

                    HtmlToPdf.strExample source = new HtmlToPdf.strExample();
                    Callable<Map<String, Object>> task = () -> {
                        try {

                            byte[] buf = downloadImageFromURL("https://demoda.vn/wp-content/uploads/2022/01/hinh-nen-4k-laptop-va-pc-800x500.jpg");
                            Path image1Path = imagesDir.resolve("image1.jpg");
                            byte[] image2 = downloadImageFromURL("https://d1hjkbq40fs2x4.cloudfront.net/2017-08-21/files/landscape-photography_1645.jpg");
                            if(buf != null){
                                Files.write(image1Path, buf, StandardOpenOption.CREATE);
                            }
                            Path image2Path = imagesDir.resolve("image2.jpg");
                            if(image2 != null){
                                Files.write(image2Path, image2, StandardOpenOption.CREATE);
                            }
                            System.out.println(image1Path.toString().replaceAll("\\\\", "/"));
                            System.out.println(image2Path.toString().replaceAll("\\\\", "/"));
                            source.setTraffic_image1(image1Path.toString().replaceAll("\\\\", "/"));
                            source.setTraffic_image2(image2Path.toString().replaceAll("\\\\", "/"));
                            source.setTraffic_image3(image1Path.toString().replaceAll("\\\\", "/"));
                            source.setTraffic_image4(image2Path.toString().replaceAll("\\\\", "/"));
                            html.setSource(source);

                            Map<String, Object> dataReturn = new HashMap<>();
                            String htmlPath = "static/HAVP.html"; // Đổi đường dẫn HTML tại đây
                            String htmlContent = html.readContentFromFile(htmlPath);
                            htmlContent = html.handleHAVP(htmlContent,html.getSource());
                            byte[] pdfData = convertHTMLToPdf(htmlContent);
                            htmlContent = html.readContentFromFile("static/TBVP.html");
                            htmlContent = html.handleHAVP(htmlContent, html.getSource());
                            byte[] pdfData1 = convertHTMLToPdf(htmlContent);
                            htmlContent = html.readContentFromFile("static/test.html");
                            byte[] pdfData2 = convertHTMLToPdf(htmlContent);

                            List<byte[]> allPdf = new ArrayList<>();
                            allPdf.add(pdfData);
                            allPdf.add(pdfData1);
                            allPdf.add(pdfData2);

                            dataReturn.put("name", pdfFileName);
                            dataReturn.put("data", allPdf);
                            //xóa folder temp
                            return dataReturn;
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        return null;
                    };

                    tasks.add(task);
                }

            // Thực hiện tất cả các nhiệm vụ đồng thời
            List<Future<Map<String, Object>>> futures = executorService.invokeAll(tasks);
            int k = 0;
            for (Future<Map<String, Object>> future : futures) {

                String pdfFileName = (String) future.get().get("name");
                List<byte[]> datas = (List<byte[]>) future.get().get("data");
                k++;
                for (byte[] data: datas){
                    String name = String.valueOf(UUID.randomUUID());
                    name += ".pdf";
                    zip.putNextEntry(new ZipEntry(pdfFileName+"/"+name));
                    zip.write(data);
                    zip.closeEntry();
                }
            }

            // Đóng tệp ZIP
            zip.close();
            // Đóng thư mục tạm thời
             // Thay thế bằng đường dẫn của thư mục tempDir của bạn

            if (tempDir != null && !tempDir.toString().isEmpty()) {
                deleteTempDir(new File(tempDir.toString()));
            } else {
                System.out.println("Thư mục không tồn tại.");
            }

            // Tạo tên tệp ZIP và trả về cho người dùng
            String zipFileName = "test.zip";
            // ...Thêm mã để trả về ResponseEntity với tệp ZIP

            // Đóng ExecutorService
            executorService.shutdown();

            String zipFileNames = "test.zip";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.add("Content-Disposition", "attachment; filename=" + zipFileNames);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(new ByteArrayResource(zipOutputStream.toByteArray()));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return  ResponseEntity.ok("hello");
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

    public static byte[] downloadImageFromURL(String imageUrl) {
        try {
            URL url = new URL(imageUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();

            // Kiểm tra xem kết nối có phản hồi OK (200) không
            if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                InputStream in = new BufferedInputStream(connection.getInputStream());
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[1024];
                int n;

                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                }

                out.close();
                in.close();
                return out.toByteArray(); // Trả về mảng byte của hình ảnh
            } else {
                System.out.println("URL không tồn tại hoặc không phản hồi OK.");
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return null; // Trả về null nếu không thành công
    }
}
