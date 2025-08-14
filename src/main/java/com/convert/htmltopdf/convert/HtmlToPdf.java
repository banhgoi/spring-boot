package com.convert.htmltopdf.convert;

import com.convert.htmltopdf.country.SearchCountry;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.bind.annotation.*;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.pdf.PdfWriter;
import com.itextpdf.tool.xml.XMLWorkerHelper;
import sun.net.www.http.HttpClient;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@RestController
@RequestMapping("api")
public class HtmlToPdf {

    @GetMapping("downImage")
    public ResponseEntity<?> downs(HttpServletRequest request){
        try {
            String url = "";
            String tempFilePath = "downloaded.temp"; // Tên tệp tạm thời
            String zipFilePath = "output.zip"; // Tên tệp ZIP đích
            String domain = domain(request);
            System.out.println(domain);
            // Tạo kết nối đến URL
            URL fileUrl = new URL(url);
            HttpURLConnection connection = (HttpURLConnection) fileUrl.openConnection();
            int responseCode = connection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                // Tạo luồng đọc từ URL
                InputStream inputStream = connection.getInputStream();

                // Tạo luồng ghi tới tệp tạm thời
                FileOutputStream outputStream = new FileOutputStream(tempFilePath);

                // Đọc dữ liệu từ URL và ghi vào tệp tạm thời
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                // Đóng các luồng
                inputStream.close();
                outputStream.close();

                // Đổi tên tệp tạm thời thành tên tệp .jpg
                File tempFile = new File(tempFilePath);
                File jpgFile = new File("downloaded12.jpg"); // Tên tệp .jpg
                if (tempFile.renameTo(jpgFile)) {
                    System.out.println("Tải và đổi tên tệp thành công.");

                    // Thêm tệp .jpg vào tệp ZIP
                    ByteArrayOutputStream zipOutputStream = new ByteArrayOutputStream();
                    ZipOutputStream zip = new ZipOutputStream(zipOutputStream);
                    addToZip(jpgFile, zip);
                    zip.close();
                    zipOutputStream.close();

                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
                    headers.add("Content-Disposition", "attachment; filename=" + zipFilePath);
                    jpgFile.delete();
                    return ResponseEntity.ok()
                            .headers(headers)
                            .body(new ByteArrayResource(zipOutputStream.toByteArray()));
                } else {
                    System.out.println("Không thể đổi tên tệp.");
                }
            } else {
                System.out.println("Không thể tải tệp.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return ResponseEntity.ok("Hello");
    }
    public String domain(HttpServletRequest request){
        // Lấy giá trị header "Host" từ request
        String hostHeader = request.getHeader("Host");

        if (hostHeader != null) {
            // Chia chuỗi hostHeader để lấy tên miền và cổng
            String[] parts = hostHeader.split(":");

            if (parts.length >= 2) {
                String domain = parts[0];
                String port = parts[1];
                return "Tên miền là: " + domain + ", Cổng là: " + port;
            } else {
                return "Không thể lấy tên miền và cổng từ header request.";
            }
        } else {
            return "Không thể lấy tên miền và cổng từ header request.";
        }
    }
    private static void addToZip(File file, ZipOutputStream zipOutputStream) throws IOException {
        FileInputStream fileInputStream = new FileInputStream(file);
        ZipEntry zipEntry = new ZipEntry(file.getName());
        zipOutputStream.putNextEntry(zipEntry);

        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = fileInputStream.read(buffer)) != -1) {
            zipOutputStream.write(buffer, 0, bytesRead);
        }

        fileInputStream.close();
        zipOutputStream.closeEntry();
    }
    private byte[] cutImage(byte[] images){
        try{
            byte[] pdfByteArray = images;
            // Toạ độ và kích thước cần cắt
            float x = 175; // Điểm bắt đầu cắt theo trục X
            float y = 1700; // Điểm bắt đầu cắt theo trục Y
            float width = 2000; // Chiều rộng của vùng cắt
            float height = 1500  ; // Chiều cao của vùng cắt
            ByteArrayInputStream inputStream = new ByteArrayInputStream(pdfByteArray);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            // Tạo một đối tượng PDDocument từ tệp PDF
//            PDDocument document = PDDocument.load(new File(pdfFilePath));
            PDDocument document = PDDocument.load(inputStream);

            int pageIndex = 0; // Chọn trang cần cắt
            PDPage page = document.getPage(pageIndex);

            // Tạo ảnh từ vùng đã cắt
            BufferedImage image = extractImageFromPage(page, x, y, width, height, document);

            // Lưu ảnh thành tệp hình ảnh
            String outputImagePath = "output1.png";
            ImageIO.write(image, "png", outputStream);

            System.out.println("Đã cắt và lưu thành công ảnh.");
            return outputStream.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
    private byte[] cutImage2(byte[] images){
        try{
            byte[] pdfByteArray = images;
            // Toạ độ và kích thước cần cắt
            float x = 30; // Điểm bắt đầu cắt theo trục X
            float y = 10; // Điểm bắt đầu cắt theo trục Y
            float width = 2250; // Chiều rộng của vùng cắt
            float height = 1580  ; // Chiều cao của vùng cắt
            ByteArrayInputStream inputStream = new ByteArrayInputStream(pdfByteArray);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            // Tạo một đối tượng PDDocument từ tệp PDF
//            PDDocument document = PDDocument.load(new File(pdfFilePath));
            PDDocument document = PDDocument.load(inputStream);

            int pageIndex = 0; // Chọn trang cần cắt
            PDPage page = document.getPage(pageIndex);

            // Tạo ảnh từ vùng đã cắt
            BufferedImage image = extractImageFromPage(page, x, y, width, height, document);

            // Lưu ảnh thành tệp hình ảnh
            String outputImagePath = "output1.png";
            ImageIO.write(image, "png", outputStream);

            System.out.println("Đã cắt và lưu thành công ảnh.");
            return outputStream.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
    private static BufferedImage extractImageFromPage(PDPage page, float x, float y, float width, float height, PDDocument document) throws IOException {
        int dpi = 300; // Độ phân giải (dots per inch) của ảnh

        // Tạo renderer
        PDFRenderer pdfRenderer = new PDFRenderer(document);

        // Tính toán kích thước ảnh
        int imageWidth = (int) (width * dpi / 72f); // 1 inch = 72 điểm
        int imageHeight = (int) (height * dpi / 72f);

        // Tạo ảnh trống
        BufferedImage image = pdfRenderer.renderImageWithDPI(0, dpi);

        return image.getSubimage((int) x, (int) y, (int) width, (int) height);
    }
    public static byte[] convertPdfToByteArray(String pdfFilePath) throws IOException {
        PDDocument document = PDDocument.load(new File(pdfFilePath));

        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        document.save(byteArrayOutputStream);

        byte[] pdfByteArray = byteArrayOutputStream.toByteArray();

        document.close();
        byteArrayOutputStream.close();

        return pdfByteArray;
    }
    @GetMapping("")
    public ResponseEntity<?> dowloadPDF(){
        String pathHTML = "static/GOP.html";
        String formTBVP = "";
        try {
            formTBVP  = readContentFromFile(pathHTML);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        strExample source = new strExample();
        setTypeLocation(source);
        formTBVP = handleHAVP(formTBVP, source);
        byte[] arrTBVP = null;
        try {
            arrTBVP = convertHTMLToPdf(formTBVP);
            arrTBVP = cutImage2(arrTBVP);
        } catch (DocumentException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.add("Content-Disposition", "attachment; filename=TBVP.png");
        //headers.setContentDispositionFormData("attachment", namezip);

        return ResponseEntity.ok()
                .headers(headers)
                .body(arrTBVP);
    }
    @PostMapping("download")
    public ResponseEntity<?> dowloadfile(@RequestBody FormDowload formDowload){
        try {
            ByteArrayOutputStream zipOutputStream = new ByteArrayOutputStream();
            ZipOutputStream zip = new ZipOutputStream(zipOutputStream);

            for (FormDowload.TrafficDownload item : formDowload.getTrafficDownload()){
                String folder1 = item.getDate();
                ZipEntry folderEntry = new ZipEntry(folder1+"/");
                zip.putNextEntry(folderEntry);

                for(FormDowload.TrafficError trafficError : item.getTrafficList()){
                    //check bien so
                    String bienso = trafficError.getLicencePlate();
                    int count = 0;
                    // TODO replace for id by traffic list
                    for (  String id : trafficError.getTrafficId()){
                        String folder2 = folder1+"/";
                        if (count > 0){
                            folder2 += bienso+"-"+count;
                        }
                        else if (count == 0){
                            folder2 += bienso;
                        }
                        count++;
                        File tempDir = new File("tempDir");
                        tempDir.mkdirs();
                        //TODO import image from URL
                        String nameImage = "image1.jpg";
                        URL urlImage1 = new URL("https://demoda.vn/wp-content/uploads/2022/01/hinh-nen-4k-laptop-va-pc-800x500.jpg");
                        InputStream in = new BufferedInputStream(urlImage1.openStream());
                        ByteArrayOutputStream out = new ByteArrayOutputStream();
                        byte[] buf = downloadImageFromURL("https://demoda.vn/wp-content/uploads/2022/01/hinh-nen-4k-laptop-va-pc-800x500.jpg");
                        int n = 0;
                        while (-1!=(n=in.read(buf)))
                        {
                            out.write(buf, 0, n);
                        }
                        out.close();
                        in.close();
                        byte[] response = out.toByteArray();
                        ZipEntry imageEntry = new ZipEntry(folder2+"/"+nameImage);
                        zip.putNextEntry(imageEntry);
                        zip.write(response);
                        zip.closeEntry();
                        File imageFile = new File(tempDir, "image.jpg");
                        FileOutputStream imageFileOutputStream = new FileOutputStream(imageFile);
                        imageFileOutputStream.write(response);
                        imageFileOutputStream.close();
                        // Xóa thư mục tạm



                        // TODO add pdf to folder
                        System.out.println(folder2);
                        // Create a directory "folder1" within "folder"
                        ZipEntry folder1Entry = new ZipEntry(folder2+"/");
                        zip.putNextEntry(folder1Entry);
                        // TODO handel call data add form data
                        strExample source = new strExample();
                        setTypeLocation(source);
                        // TODO add data to str success
                        //add HAVP
                        String namePDF = "HAVP.pdf";
                        String form = "static/HAVP.html";
                        //TODO handel phieu
                        String htmlHAVP = "";
                        htmlHAVP = readContentFromFile(form);
                        htmlHAVP = handleHAVP(htmlHAVP, source);
                        byte[] outPDF = convertHTMLToPdf(htmlHAVP);
                        ZipEntry pdf =  new ZipEntry(folder2+"/"+namePDF);
                        zip.putNextEntry(pdf);
                        zip.write(outPDF);
                        zip.closeEntry();
                        // convert to image
                        byte[] pdfConvert = cutImage(outPDF);
                        ZipEntry imagepdf =  new ZipEntry(folder2+"/"+"namePDF.png");
                        zip.putNextEntry(imagepdf);
                        zip.write(pdfConvert);
                        zip.closeEntry();


                        // add PHIEU GUI
                        String namePhieuGui = "PHIEUGUI.pdf";
                        String formPhieuGui = "static/test.html";
                        formPhieuGui = readContentFromFile(formPhieuGui);
                        formPhieuGui = hadlePhieuGui(formPhieuGui, source);
                        byte[] phieugui = convertHTMLToPdf(formPhieuGui);
                        ZipEntry pPdf = new ZipEntry(folder2+"/"+namePhieuGui);
                        zip.putNextEntry(pPdf);
                        zip.write(phieugui);
                        zip.closeEntry();
                        //TODO adđ TBVP
                        String nameTBVP = "TBVP.pdf";
                        String formTBVP = "static/TBVP.html";
                        formTBVP = readContentFromFile(formTBVP);
                        formTBVP = handleTBVP(formTBVP, source);
                        byte[] TBVPByte = convertHTMLToPdf(formTBVP);
                        ZipEntry TBVPPdf = new ZipEntry(folder2+"/"+nameTBVP);
                        zip.putNextEntry(TBVPPdf);
                        zip.write(TBVPByte);
                        zip.closeEntry();
                        // TODO add video in zip
                        String nameVideo = "video.mp4";
                        String linkVideo = "static/video.mp4";
                        Resource resource = new ClassPathResource(linkVideo);
                        byte[] fileData = FileCopyUtils.copyToByteArray(resource.getInputStream());
//                        FileInputStream fis = new FileInputStream(linkVideo);
                        ZipEntry videoEntry = new ZipEntry(folder2+"/"+nameVideo);
                        zip.putNextEntry(videoEntry);
                        // Đọc dữ liệu từ tệp hình ảnh và ghi vào tệp ZIP
//
                        zip.write(fileData);
                        // Đóng ZipEntry
                        zip.closeEntry();





//                        fis.close();
                        deleteTempDir(tempDir);

                    }
                }
            }
            zip.close();
            Date currentDate = new Date();

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(currentDate);
            String namezip =  calendar.get(Calendar.DAY_OF_MONTH)+"/";
            namezip +=  (calendar.get(Calendar.MONTH) + 1)+"/";
            namezip +=  calendar.get(Calendar.YEAR);
            namezip +=  "-zip_Traffic_error.zip";
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.add("Content-Disposition", "attachment; filename="+namezip);
            //headers.setContentDispositionFormData("attachment", namezip);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(new ByteArrayResource(zipOutputStream.toByteArray()));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ResponseEntity.ok("hello");
    }
    public static void deleteTempDir(File directory) {
        if (directory.exists()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        deleteTempDir(file);
                    } else {
                        file.delete();
                    }
                }
            }
            directory.delete();
        }
    }
    public static byte[] convertPdfToImage(byte[] pdf){
        byte[] pdfByteArray = pdf; // Thay thế bằng dữ liệu PDF thực tế

        // Thư mục chứa hình ảnh đầu ra
        String outputDir = "output_images/";

        try {
            // Chuyển byte array PDF thành PDDocument
            PDDocument document = PDDocument.load(new ByteArrayInputStream(pdfByteArray));
            // Khởi tạo đối tượng PDFRenderer
            PDFRenderer pdfRenderer = new PDFRenderer(document);
            // Tạo thư mục đầu ra nếu nó không tồn tại
            // Khởi tạo một mảng byte để lưu trữ hình ảnh
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

            // Lặp qua các trang của PDF và chuyển đổi chúng thành hình ảnh
            for (int pageIndex = 0; pageIndex < document.getNumberOfPages(); pageIndex++) {
                BufferedImage image = pdfRenderer.renderImageWithDPI(pageIndex, 300, ImageType.RGB);

                // Chuyển hình ảnh thành mảng byte và ghi vào ByteArrayOutputStream
                ImageIO.write(image, "png", byteArrayOutputStream);
            }
            // Lấy mảng byte từ ByteArrayOutputStream
            byte[] imageBytes = byteArrayOutputStream.toByteArray();
            // Đóng tài liệu PDF
            document.close();
            byteArrayOutputStream.close();
            // Đóng tài liệu PDF
            document.close();
            System.out.println("Chuyển đổi hoàn tất.");
            return imageBytes;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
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
    public strExample source;

    public strExample getSource() {
        return source;
    }

    public void setSource(strExample source) {
        this.source = source;
    }

    public String hadlePhieuGui(String phieugui, strExample source){
        SearchCountry searchCountry = new SearchCountry();

        String strOut = phieugui.replaceFirst("PROVINCE",searchCountry.searchProvine(source.provinceId).getName_with_type().toUpperCase());

        strOut = strOut.replaceFirst("DISTRICT",searchCountry.searchDistrict(source.districtId, source.provinceId).getName_with_type().toUpperCase());
        String sub_province = getProvince(source.getProvinceType(),source);
        String sub_district = getDistinct(source.getDistrictType(),source);

        strOut = strOut.replaceFirst("SUB_PROVINCE", sub_province);
        Date currentDate = new Date();

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(currentDate);

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1; // Vì tháng trong Calendar bắt đầu từ 0
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        // number page
        String number = day<10?"0"+day:String.valueOf(day);
        number += month<10?"0"+month:String.valueOf(month);
        number += String.valueOf(year)+"-0002";
        strOut =strOut.replaceFirst("NUMBER", source.getInfoNumber()+"/PG/CA"+source.provinceType);
        strOut =strOut.replaceFirst("NUMBER1", number+"/CA"+source.provinceType);

        strOut = strOut.replaceAll("DAY", day<10?"0"+day:String.valueOf(day));
        strOut = strOut.replaceAll("MONTH", month<10?"0"+String.valueOf(month):String.valueOf(month));
        strOut = strOut.replaceAll("YEAR.", year+".");

        strOut = strOut.replaceAll("DISTRICT1", downStringCase(source,sub_district,"DISTRICT"));
        strOut = strOut.replaceAll("PROVINCE1",downStringCase(source,sub_province,"PROVINCE"));

        strOut = strOut.replaceAll("WARDS", searchCountry.searchWards(source.vehicleOwner_wardsId, source.vehicleOwner_district).getName());
        strOut = strOut.replaceFirst("OWNER_NAME", source.vehicleOwner_fullName.toUpperCase());
        String fullAddress =source.vehicleOwner_address +", "+ searchCountry.searchWards(source.vehicleOwner_wardsId, source.vehicleOwner_district).getPath_with_type();
        strOut = strOut.replaceFirst("FULL_ADDRESS", fullAddress.toUpperCase());
        strOut = strOut.replaceAll("VEHICLE", "Ô tô");
        strOut = strOut.replaceAll("LICENCE_PLATE", source.description_licencePlate);
        strOut = strOut.replaceAll("TYPE_ERROR", source.typeError);
        strOut = strOut.replaceFirst("OWNER_NAME", source.vehicleOwner_fullName.toUpperCase());
        if (source.headConfirmation){
            strOut = strOut.replaceFirst("PHOPHONG", "");
        }
        else {
            strOut = strOut.replaceFirst("PHOPHONG", "PHÓ PHÒNG");
        }
        strOut = strOut.replaceFirst("OWNER_NAME", source.vehicleOwner_fullName);

        StringBuilder stringBuilder = new StringBuilder(source.trafficConfig_phone);
        stringBuilder.insert(4,'.');
        stringBuilder.insert(8,'.');
        strOut = strOut.replaceFirst("PHONE", stringBuilder.toString());
        strOut = strOut.replaceAll("SAVE_CA","CA"+source.provinceType);
        return strOut;
    }
    // handel viet hoa chu cai dau chang han thanh pho Ha Noi
    public String downStringCase(strExample source, String sub, String type){
        String strOut = "";
        if(type.equals("DISTRICT")){
            if(source.districtType.equals("TP")){
                strOut = "thành phố "+sub;
            }
            if(source.districtType.equals("Q")){
                strOut = "quận "+sub;
            }
            if(source.districtType.equals("H")){
                strOut = "huyện "+sub;
            }
            if(source.districtType.equals("thanh-pho")){
                strOut = "thành phố "+sub;
            }
            if(source.districtType.equals("quan")){
                strOut = "quận "+sub;
            }
            if(source.districtType.equals("huyen")){
                strOut = "huyện "+sub;
            }
        }
        if(type.equals("PROVINCE")){
            if(source.provinceType.equals("TP")){
                strOut = "thành phố "+sub;
            }if(source.provinceText.equals("T")){
                strOut = "tỉnh ";
            }
            if(source.provinceType.equals("thanh-pho")){
                strOut = "thành phố "+sub;
            }if(source.provinceText.equals("tinh")){
                strOut = "tỉnh ";
            }
        }

        return strOut;
    }
    public void setTypeLocation(strExample source){
        // get province and district
        SearchCountry searchCountry = new SearchCountry();
        String province = searchCountry.searchProvine(source.provinceId).getName_with_type();
        String district = searchCountry.searchDistrict(source.districtId,source.provinceId).getName_with_type();
        source.setProvinceText(province);
        source.setDistrictText(district);
        String subProvince = province.split(" ")[0];
        String subDistrict = district.split(" ")[0];
        String provinceType = "" ;
        String districtType = "";

       if(subProvince.equals("Tỉnh")){
            provinceType = "T";
        }
        if(subProvince.equals("Thành")){
            provinceType = "TP";
        }
        // check district
        if(subDistrict.equals("Quận")){
            districtType = "Q";
        }
        if(subDistrict.equals("Huyện")){
            districtType = "H";
        }
        if(subDistrict.equals("Thành")){
            districtType = "TP";
        }
        source.setDistrictType(districtType);
        source.setProvinceType(provinceType);
    }
    public String handleTBVP(String TBVP, strExample source){
        SearchCountry searchCountry = new SearchCountry();
        TBVP = hadlePhieuGui(TBVP,source);
        // time and date
        SimpleDateFormat inputFormat = new SimpleDateFormat("HH:mm:ss dd/MM/yyyy");
        Date date = new Date();
        try {
            date = inputFormat.parse(source.violationDate);
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1; // Tháng trong Calendar bắt đầu từ 0
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        String time = date.getHours()+":"+date.getMinutes()+":"+date.getSeconds();
        String dateTime = day<10?"0"+day:day+"/";
        dateTime += month<10?"0"+month:month;
        dateTime += "/"+year;
        TBVP = TBVP.replaceAll("TIME",time);
        TBVP = TBVP.replaceAll("DATE_ERROR",dateTime);
        String fullAddressError = source.traffic_location+", ";
        fullAddressError += searchCountry.searchWards(source.traffic_wards,source.traffic_district).getPath_with_type();
        TBVP = TBVP.replaceAll("ADDRESS_ERROR",fullAddressError);

        TBVP = TBVP.replaceFirst("ADDRESS_CA",source.config_address);
        TBVP = TBVP.replaceAll("CAMERA_NAME",source.traffic_cam);
        TBVP = TBVP.replaceAll("DISTRICT2",searchCountry.searchDistrict(source.vehicleOwner_district,source.vehicleOwner_province).getName_with_type());
        TBVP = TBVP.replaceAll("PROVINCE2",searchCountry.searchProvine(source.vehicleOwner_province).getName_with_type());
        TBVP = TBVP.replaceAll("LOCATION_X",source.traffic_location_x);
        TBVP = TBVP.replaceAll("LOCATION_Y",source.traffic_location_y);

        TBVP = TBVP.replaceAll("IMAGE1",source.traffic_image1);
        System.out.println(source.traffic_image2);
        TBVP = TBVP.replaceAll("IMAGE2",source.traffic_image2);

        TBVP = TBVP.replaceAll("IMAGE3",source.traffic_image3);
        TBVP = TBVP.replaceAll("IMAGE4",source.traffic_image4);
//        System.out.println(TBVP);

        return TBVP;
    }

    public String handleHAVP(String HAVP, strExample source){

        String sub_province = getProvince(source.provinceType,source);
        String sub_district = getDistinct(source.districtType,source);

        HAVP = HAVP.replaceAll("DISTRICT1", downStringCase(source,sub_district,"DISTRICT"));
        HAVP = HAVP.replaceAll("PROVINCE1",downStringCase(source,sub_province,"PROVINCE"));
        HAVP = handleTBVP(HAVP,source);

        return  HAVP;
    }
    public String getProvince(String type, strExample source){
        String sub_province = "";
        if("TP".equals(type)){
            String[] str = source.provinceText.split(" ");
            for (int i = 0; i < str.length; i++){
                if(i >= 2){
                    sub_province += str[i]+ " ";
                }
            }
        }
        if("T".equals(type)){
            String[] str = source.provinceText.split(" ");
            for (int i = 0; i < str.length; i++){
                if(i >= 1){
                    sub_province += str[i]+ " ";
                }
            }
        }
        return sub_province;
    }
    public String getDistinct(String type, strExample source){
        String sub_province = "";
        if("TP".equals(type)){
            String[] str = source.districtText.split(" ");
            for (int i = 0; i < str.length; i++){
                if(i >= 2){
                    sub_province += str[i]+ " ";
                }
            }
        }
        if("Q".equals(type)){
            String[] str = source.districtText.split(" ");
            for (int i = 0; i < str.length; i++){
                if(i >= 1){
                    sub_province += str[i]+ " ";
                }
            }
        }
        if("H".equals(type)){
            String[] str = source.districtText.split(" ");
            for (int i = 0; i < str.length; i++){
                if(i >= 1){
                    sub_province += str[i]+ " ";
                }
            }
        }
        return sub_province;
    }
    public String readerFileHTML(String filePath){
        String htmlContent;
        try {
            StringBuilder html = new StringBuilder();
            BufferedReader reader = new BufferedReader(new FileReader(filePath));
            String line;
            while (true) {
                if (!((line = reader.readLine()) != null)) break;
//                        line = line.replaceAll("TRUONGPHONG","PHÓ PHÒNG");
                html.append(line).append("\n");
            }
            htmlContent = html.toString();
            reader.close();
        } catch (FileNotFoundException ex) {
            throw new RuntimeException(ex);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
        return htmlContent;
    }
    public String readContentFromFile(String filePath) throws IOException {
        // Sử dụng ClassPathResource để đọc file từ thư mục resources trong JAR
        Resource resource = new ClassPathResource(filePath);

        // Sử dụng FileCopyUtils để đọc dữ liệu từ Resource thành mảng byte và chuyển thành chuỗi UTF-8
        byte[] fileData = FileCopyUtils.copyToByteArray(resource.getInputStream());
        return new String(fileData, StandardCharsets.UTF_8);
    }

    public static class strExample{
        String[] typeErrors = {"",
                "Không chấp hành hiệu lệnh của tin hiệu giao thông",
                "Không chấp hành hiệu lệnh, chỉ dẫn của biển báo, vạch kẻ đường"};
        public String provinceText = " ";
        public String provinceId = "01";
        public String districtText = " ";
        public String districtId = "001";
        public String provinceType = "";
        public String districtType = "";
        public String vehicleOwner_address = "1 Trần Nhân Tông";
        // data of trafic
        public  String traffic_location = "Ngã Tư An Dương Vương";
        public  String traffic_cam = "CAM 001 Ngã Tư An Dương Vương";
        public  String traffic_image1 = "E:/convertpdf/src/main/resources/image/phuongtien.PNG";
        public  String traffic_image2 = "E:/convertpdf/src/main/resources/image/toancanh.PNG";
        public  String traffic_image3 = "E:/convertpdf/src/main/resources/image/bienso.PNG";
        public  String traffic_image4 = "E:/convertpdf/src/main/resources/image/bando.PNG";
        public  String traffic_location_x = "26.32443324";
        public  String traffic_location_y = "106.2135456";
        public  String config_address = "380 Lạc Long Quân";
        public  String traffic_province = "01";
        public  String traffic_district = "001";
        public  String traffic_wards = "00001";
        //
        public String vehicleOwner_fullName = "Nguyễn Thái Bảo";
        public String vehicleOwner_wardsId = "00004";
        public String vehicleOwner_province = "01";
        public String vehicleOwner_district = "001";
        public String description_vehicleType = "moto";
        public String description_licencePlate = "99A-999.99";
        public String violationDate = "19:12:25 27/06/2023";
        public String typeError = typeErrors[1];
        public String trafficConfig_phone = "0987654321";
        public boolean headConfirmation= false;
        public String infoNumber = "01012023-1";
        public strExample() {
        }

        public String[] getTypeErrors() {
            return typeErrors;
        }

        public void setTypeErrors(String[] typeErrors) {
            this.typeErrors = typeErrors;
        }

        public String getProvinceText() {
            return provinceText;
        }

        public void setProvinceText(String provinceText) {
            this.provinceText = provinceText;
        }

        public String getProvinceId() {
            return provinceId;
        }

        public void setProvinceId(String provinceId) {
            this.provinceId = provinceId;
        }

        public String getDistrictId() {
            return districtId;
        }

        public void setDistrictId(String districtId) {
            this.districtId = districtId;
        }

        public String getDistrictText() {
            return districtText;
        }

        public void setDistrictText(String districtText) {
            this.districtText = districtText;
        }


        public String getProvinceType() {
            return provinceType;
        }

        public void setProvinceType(String provinceType) {
            this.provinceType = provinceType;
        }

        public String getDistrictType() {
            return districtType;
        }

        public String getInfoNumber() {
            return infoNumber;
        }

        public void setInfoNumber(String infoNumber) {
            this.infoNumber = infoNumber;
        }

        public void setDistrictType(String districtType) {
            this.districtType = districtType;
        }

        public String getVehicleOwner_address() {
            return vehicleOwner_address;
        }

        public void setVehicleOwner_address(String vehicleOwner_address) {
            this.vehicleOwner_address = vehicleOwner_address;
        }

        public String getTraffic_location() {
            return traffic_location;
        }

        public void setTraffic_location(String traffic_location) {
            this.traffic_location = traffic_location;
        }

        public String getTraffic_cam() {
            return traffic_cam;
        }

        public void setTraffic_cam(String traffic_cam) {
            this.traffic_cam = traffic_cam;
        }

        public String getTraffic_image1() {
            return traffic_image1;
        }

        public void setTraffic_image1(String traffic_image1) {
            this.traffic_image1 = traffic_image1;
        }

        public String getTraffic_image2() {
            return traffic_image2;
        }

        public void setTraffic_image2(String traffic_image2) {
            this.traffic_image2 = traffic_image2;
        }

        public String getTraffic_image3() {
            return traffic_image3;
        }

        public void setTraffic_image3(String traffic_image3) {
            this.traffic_image3 = traffic_image3;
        }

        public String getTraffic_image4() {
            return traffic_image4;
        }

        public void setTraffic_image4(String traffic_image4) {
            this.traffic_image4 = traffic_image4;
        }

        public String getTraffic_location_x() {
            return traffic_location_x;
        }

        public void setTraffic_location_x(String traffic_location_x) {
            this.traffic_location_x = traffic_location_x;
        }

        public String getTraffic_location_y() {
            return traffic_location_y;
        }

        public void setTraffic_location_y(String traffic_location_y) {
            this.traffic_location_y = traffic_location_y;
        }

        public String getConfig_address() {
            return config_address;
        }

        public void setConfig_address(String config_address) {
            this.config_address = config_address;
        }

        public String getTraffic_province() {
            return traffic_province;
        }

        public void setTraffic_province(String traffic_province) {
            this.traffic_province = traffic_province;
        }

        public String getTraffic_district() {
            return traffic_district;
        }

        public void setTraffic_district(String traffic_district) {
            this.traffic_district = traffic_district;
        }

        public String getTraffic_wards() {
            return traffic_wards;
        }

        public void setTraffic_wards(String traffic_wards) {
            this.traffic_wards = traffic_wards;
        }

        public String getVehicleOwner_fullName() {
            return vehicleOwner_fullName;
        }

        public void setVehicleOwner_fullName(String vehicleOwner_fullName) {
            this.vehicleOwner_fullName = vehicleOwner_fullName;
        }

        public String getVehicleOwner_wardsId() {
            return vehicleOwner_wardsId;
        }

        public void setVehicleOwner_wardsId(String vehicleOwner_wardsId) {
            this.vehicleOwner_wardsId = vehicleOwner_wardsId;
        }

        public String getVehicleOwner_province() {
            return vehicleOwner_province;
        }

        public void setVehicleOwner_province(String vehicleOwner_province) {
            this.vehicleOwner_province = vehicleOwner_province;
        }

        public String getVehicleOwner_district() {
            return vehicleOwner_district;
        }

        public void setVehicleOwner_district(String vehicleOwner_district) {
            this.vehicleOwner_district = vehicleOwner_district;
        }

        public String getDescription_vehicleType() {
            return description_vehicleType;
        }

        public void setDescription_vehicleType(String description_vehicleType) {
            this.description_vehicleType = description_vehicleType;
        }

        public String getDescription_licencePlate() {
            return description_licencePlate;
        }

        public void setDescription_licencePlate(String description_licencePlate) {
            this.description_licencePlate = description_licencePlate;
        }

        public String getViolationDate() {
            return violationDate;
        }

        public void setViolationDate(String violationDate) {
            this.violationDate = violationDate;
        }

        public String getTypeError() {
            return typeError;
        }

        public void setTypeError(String typeError) {
            this.typeError = typeError;
        }

        public String getTrafficConfig_phone() {
            return trafficConfig_phone;
        }

        public void setTrafficConfig_phone(String trafficConfig_phone) {
            this.trafficConfig_phone = trafficConfig_phone;
        }

        public boolean isHeadConfirmation() {
            return headConfirmation;
        }

        public void setHeadConfirmation(boolean headConfirmation) {
            this.headConfirmation = headConfirmation;
        }
    }
    // get data from Traffic and traffic config
    public strExample setSource(){
        strExample source = new strExample();
        source.setProvinceText("");
        source.setProvinceId("");
        source.setProvinceType("");
        //
        source.setDistrictId("");
        source.setDistrictText("");
        source.setDistrictType("");
        //
        source.setVehicleOwner_address("");
        //
        source.setTraffic_location("");
        source.setTraffic_cam("");
        source.setTraffic_image1("");
        source.setTraffic_image2("");
        source.setTraffic_image3("");
        source.setTraffic_image4("");
        source.setTraffic_location_x("");
        source.setTraffic_location_y("");
        source.setConfig_address("");
        source.setTraffic_province("");
        source.setTraffic_district("");
        source.setTraffic_wards("");
        //
        source.setVehicleOwner_fullName("");
        source.setVehicleOwner_wardsId("");
        source.setVehicleOwner_province("");
        source.setVehicleOwner_district("");
        //
        source.setDescription_vehicleType("");
        source.setDescription_licencePlate("");
        //
        source.setViolationDate("");
        source.setTypeError("1");
        //
        source.setTrafficConfig_phone("");
        //
        source.setHeadConfirmation(false);
        //
        return source;
    }


    @GetMapping("downloads")
    public ResponseEntity<?> downloadFiles() {
        try {
            ByteArrayOutputStream zipOutputStream = new ByteArrayOutputStream();
            ZipOutputStream zip = new ZipOutputStream(zipOutputStream);

            ExecutorService executorService = Executors.newFixedThreadPool(2); // Đổi số luồng tại đây
            List<Callable<Void>> tasks = new ArrayList<>();

            for (int i = 0; i < 2; i++) {
                String folder1 = "folder"+i;
                ZipEntry folderEntry = new ZipEntry(folder1 + "/");
                zip.putNextEntry(folderEntry);

                for (int j = 0; j < 3; j++) {

                    String finalFolder = folder1+"/bienso-"+i+"-"+j;
                    Callable<Void> task = () -> {
                        try {
                            // Đồng bộ hóa truy cập vào tệp ZIP
                            synchronized (zip) {
                                handleTrafficItem(zip, finalFolder);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        return null;
                    };

                    tasks.add(task);
                }
            }

            // Thực hiện tất cả các nhiệm vụ đồng thời
            List<Future<Void>> futures = executorService.invokeAll(tasks);
            for (Future<Void> future : futures) {
                future.get();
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

    private void handleTrafficItem(ZipOutputStream zip, String folder2) throws Exception {
        strExample source = new strExample();
        setTypeLocation(source);

        // Xử lý HAVP
        String namePDF = "HAVP.pdf";
        String form = "static/HAVP.html";
        String htmlHAVP = readContentFromFile(form);
        htmlHAVP = handleHAVP(htmlHAVP, source);
        byte[] outPDF = convertHTMLToPdf(htmlHAVP);
        addToZip(zip, folder2 + "/" + namePDF, outPDF);

        // Xử lý PHIEU GUI
        String namePhieuGui = "PHIEUGUI.pdf";
        String formPhieuGui = "static/test.html";
        formPhieuGui = readContentFromFile(formPhieuGui);
        formPhieuGui = hadlePhieuGui(formPhieuGui, source);
        byte[] phieuGui = convertHTMLToPdf(formPhieuGui);
        addToZip(zip, folder2 + "/" + namePhieuGui, phieuGui);

        // Xử lý TBVP
        String nameTBVP = "TBVP.pdf";
        String formTBVP = "static/TBVP.html";
        formTBVP = readContentFromFile(formTBVP);
        formTBVP = handleTBVP(formTBVP, source);
        byte[] TBVPByte = convertHTMLToPdf(formTBVP);
        addToZip(zip, folder2 + "/" + nameTBVP, TBVPByte);

        // Xử lý video
        String nameVideo = "video.mp4";
        String linkVideo = "static/video.mp4";
        Resource resource = new ClassPathResource(linkVideo);
        byte[] fileData = FileCopyUtils.copyToByteArray(resource.getInputStream());
        addToZip(zip, folder2 + "/" + nameVideo, fileData);

        // Xử lý ảnh từ URL
        String nameImage = "image1.jpg";
        URL urlImage1 = new URL("https://demoda.vn/wp-content/uploads/2022/01/hinh-nen-4k-laptop-va-pc-800x500.jpg");
        InputStream in = new BufferedInputStream(urlImage1.openStream());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[1024];
        int n;
        while (-1 != (n = in.read(buf))) {
            out.write(buf, 0, n);
        }
        out.close();
        in.close();
        byte[] response = out.toByteArray();
        addToZip(zip, folder2 + "/" + nameImage, response);
    }
    private void addToZip(ZipOutputStream zipOutputStream, String path, byte[] data) throws IOException {
        ZipEntry zipEntry = new ZipEntry(path);
        zipOutputStream.putNextEntry(zipEntry);
        zipOutputStream.write(data);
        zipOutputStream.closeEntry();
    }

}
