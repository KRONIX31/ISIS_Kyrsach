package ru.isis.customeranalytics.service;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.io.InputStreamReader;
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
            InputStreamReader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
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
                        parseDecimal(record, "averageCheck")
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
