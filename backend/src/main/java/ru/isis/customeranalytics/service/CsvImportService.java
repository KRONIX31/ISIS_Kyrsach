package ru.isis.customeranalytics.service;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.isis.customeranalytics.domain.Customer;
import ru.isis.customeranalytics.domain.Gender;
import ru.isis.customeranalytics.dto.CustomerRequest;
import ru.isis.customeranalytics.dto.ImportResult;
import ru.isis.customeranalytics.repository.CustomerRepository;

@Service
@RequiredArgsConstructor
public class CsvImportService {
    private final CustomerRepository repository;
    private final CustomerMapper mapper;
    private final Validator validator;

    @Transactional
    public ImportResult importCsv(MultipartFile file) {
        List<String> errors = new ArrayList<>();
        List<Customer> validCustomers = new ArrayList<>();

        try (
            Reader reader = utf8ReaderWithoutBom(file);
            CSVParser parser = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setTrim(true)
                .build()
                .parse(reader)
        ) {
            for (CSVRecord record : parser) {
                try {
                    CustomerRequest request = new CustomerRequest(
                        parseInteger(record, "age"),
                        parseGender(record, "gender"),
                        require(record, "region"),
                        LocalDate.parse(require(record, "registrationDate")),
                        parseInteger(record, "ordersCount"),
                        parseDecimal(record, "averageCheck"),
                        parseOptionalDate(record, "lastOrderDate", LocalDate.parse(require(record, "registrationDate"))),
                        parseOptionalDecimal(record, "monthlyOrdersStdDev", BigDecimal.ZERO)
                    );
                    List<String> rowErrors = validate(request);
                    if (rowErrors.isEmpty()) {
                        validCustomers.add(mapper.toEntity(request));
                    } else {
                        errors.add("Строка " + record.getRecordNumber() + ": " + String.join("; ", rowErrors));
                    }
                } catch (RuntimeException exception) {
                    errors.add("Строка " + record.getRecordNumber() + ": " + exception.getMessage());
                }
            }
        } catch (Exception exception) {
            errors.add("Файл не удалось прочитать: " + exception.getMessage());
        }

        repository.saveAll(validCustomers);
        return new ImportResult(validCustomers.size(), errors.size(), errors.stream().limit(100).toList());
    }

    private Reader utf8ReaderWithoutBom(MultipartFile file) throws IOException {
        BufferedInputStream inputStream = new BufferedInputStream(file.getInputStream());
        inputStream.mark(3);
        byte[] bom = inputStream.readNBytes(3);
        boolean hasUtf8Bom = bom.length == 3
            && (bom[0] & 0xFF) == 0xEF
            && (bom[1] & 0xFF) == 0xBB
            && (bom[2] & 0xFF) == 0xBF;
        if (!hasUtf8Bom) {
            inputStream.reset();
        }
        return new InputStreamReader(inputStream, StandardCharsets.UTF_8);
    }

    private List<String> validate(CustomerRequest request) {
        return validator.validate(request)
            .stream()
            .map(ConstraintViolation::getMessage)
            .toList();
    }

    private String require(CSVRecord record, String header) {
        String value = record.get(header);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("поле " + header + " обязательно");
        }
        return value.trim();
    }

    private Integer parseInteger(CSVRecord record, String header) {
        return Integer.valueOf(require(record, header));
    }

    private BigDecimal parseDecimal(CSVRecord record, String header) {
        return new BigDecimal(require(record, header).replace(',', '.'));
    }

    private LocalDate parseOptionalDate(CSVRecord record, String header, LocalDate fallback) {
        if (!record.isMapped(header) || record.get(header) == null || record.get(header).isBlank()) {
            return fallback;
        }
        return LocalDate.parse(record.get(header).trim());
    }

    private BigDecimal parseOptionalDecimal(CSVRecord record, String header, BigDecimal fallback) {
        if (!record.isMapped(header) || record.get(header) == null || record.get(header).isBlank()) {
            return fallback;
        }
        return new BigDecimal(record.get(header).trim().replace(',', '.'));
    }

    private Gender parseGender(CSVRecord record, String header) {
        String value = require(record, header).toLowerCase(Locale.ROOT);
        return switch (value) {
            case "male", "m", "м", "муж", "мужской" -> Gender.MALE;
            case "female", "f", "ж", "жен", "женский" -> Gender.FEMALE;
            case "other", "o", "другой", "иное" -> Gender.OTHER;
            default -> throw new IllegalArgumentException("неизвестный пол: " + record.get(header));
        };
    }
}
