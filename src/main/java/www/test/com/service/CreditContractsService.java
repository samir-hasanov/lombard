package www.test.com.service;

import io.minio.*;
import io.minio.errors.*;
import io.minio.messages.Item;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.stereotype.Service;
import www.test.com.dto.request.CreditContractsRequest;
import www.test.com.exception.DocumentGenerationException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class CreditContractsService {

    private final MinioClient minioClient;
    private static final String creditContractsBucket = "credit-contracts";
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("credit-(\\w+)");

    public CreditContractsService(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    public String generateAndUploadCreditContract(CreditContractsRequest request) {
        try {
            // 1. Check if previous contract exists and delete it
            deletePreviousContract(request.pledgeNumber());

            // 2. Load template from MinIO
            XWPFDocument document = loadTemplateFromMinio(request.url());

            // 3. Replace placeholders
            replacePlaceholders(document, request);

            // 4. Convert Word document to byte array
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            document.write(out);
            byte[] docBytes = out.toByteArray();

            // 5. Generate file name
            String fileName = generateFileName(request.pledgeNumber());

            // 6. Upload to MinIO
            uploadToMinio(creditContractsBucket, fileName, docBytes,
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document");

            // 7. Generate and return URL
            return generateFileUrl(creditContractsBucket, fileName);

        } catch (Exception e) {
            throw new DocumentGenerationException("Sözleşme oluşturulurken hata: " + e.getMessage(), e);
        }
    }

    private void deletePreviousContract(String pledgeNumber) throws ServerException, InsufficientDataException,
            ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException,
            InvalidResponseException, XmlParserException, InternalException {

        try {
            // List all objects in the bucket
            Iterable<Result<Item>> results = minioClient.listObjects(
                    ListObjectsArgs.builder()
                            .bucket(creditContractsBucket)
                            .recursive(true)
                            .build());

            // Find and delete files matching the pledgeNumber
            for (Result<Item> result : results) {
                Item item = result.get();
                if (item.objectName().contains("contract_" + pledgeNumber + "_")) {
                    minioClient.removeObject(
                            RemoveObjectArgs.builder()
                                    .bucket(creditContractsBucket)
                                    .object(item.objectName())
                                    .build());
                    log.info("Deleted previous contract: {}", item.objectName());
                }
            }
        } catch (Exception e) {
            log.warn("Could not delete previous contract: {}", e.getMessage());
        }
    }

    private XWPFDocument loadTemplateFromMinio(String objectUrl) throws IOException, ServerException,
            InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException,
            InvalidResponseException, XmlParserException, InternalException {

        String[] parts = objectUrl.replace("http://localhost:9000/", "").split("/", 2);
        String bucketName = parts[0];
        String objectName = parts[1];

        try (InputStream stream = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectName)
                        .build())) {
            return new XWPFDocument(stream);
        }
    }

    private void uploadToMinio(String bucketName, String fileName, byte[] content, String contentType)
            throws ServerException, InsufficientDataException, ErrorResponseException,
            IOException, NoSuchAlgorithmException, InvalidKeyException, InvalidResponseException,
            XmlParserException, InternalException {

        createBucketIfNotExists(bucketName);

        try (InputStream stream = new ByteArrayInputStream(content)) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(fileName)
                            .stream(stream, content.length, -1)
                            .contentType(contentType)
                            .build());
        }
    }

    private void createBucketIfNotExists(String bucketName) throws ServerException, InsufficientDataException,
            ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException,
            InvalidResponseException, XmlParserException, InternalException {

        boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        if (!found) {
            minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
        }
    }

    private String generateFileName(String pledgeNumber) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd_HHmmss");
        String dateStr = dateFormat.format(new Date());
        return String.format("contract_%s_%s_%s.docx",
                pledgeNumber,
                dateStr,
                UUID.randomUUID().toString().substring(0, 6));
    }

    private String generateFileUrl(String bucketName, String fileName) {
        return String.format("http://localhost:9000/%s/%s", bucketName, fileName);
    }

    private void replacePlaceholders(XWPFDocument document, CreditContractsRequest request) {
        for (XWPFParagraph paragraph : document.getParagraphs()) {
            replaceInParagraph(paragraph, request);
        }

        for (XWPFTable table : document.getTables()) {
            for (XWPFTableRow row : table.getRows()) {
                for (XWPFTableCell cell : row.getTableCells()) {
                    for (XWPFParagraph paragraph : cell.getParagraphs()) {
                        replaceInParagraph(paragraph, request);
                    }
                }
            }
        }
    }

    private void replaceInParagraph(XWPFParagraph paragraph, CreditContractsRequest request) {
        String text = paragraph.getText();
        if (text == null || text.isEmpty()) {
            return;
        }

        Matcher matcher = PLACEHOLDER_PATTERN.matcher(text);
        if (matcher.find()) {
            String newText = replacePlaceholders(text, request);

            for (int i = paragraph.getRuns().size() - 1; i >= 0; i--) {
                paragraph.removeRun(i);
            }

            XWPFRun newRun = paragraph.createRun();
            newRun.setText(newText);
            newRun.setFontFamily("Times New Roman");
            newRun.setFontSize(12);
        }
    }

    private String replacePlaceholders(String text, CreditContractsRequest request) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        String currentDate = dateFormat.format(new Date());
        log.info("Pledge number: {}", request.pledgeNumber());

        text = text.replace("credit-pledgeNumber", request.pledgeNumber());
        text = text.replace("12/04/2025", currentDate);
        text = text.replace("credit-percentage", request.interestRate().toString());
        text = text.replace("credit-amount", request.amount().toString());
        text = text.replace("credit-phoneNumber", request.phoneNumbers());
        text = text.replace("credit-idNumber", "AZE" + request.pledgeNumber().replaceAll("[^0-9]", ""));

        return text;
    }
}