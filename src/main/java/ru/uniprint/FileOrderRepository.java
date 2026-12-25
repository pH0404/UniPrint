package ru.uniprint;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

import static java.nio.file.StandardOpenOption.*;

public final class FileOrderRepository implements OrderRepository {
    private final Path file;

    public FileOrderRepository(Path file) {
        this.file = Objects.requireNonNull(file);
    }

    @Override
    public void save(PrintOrder order) {
        PrintRequest r = order.request();
        String line = String.join(";", r.type().name(), Integer.toString(r.pages()),
                r.customer().name(), Boolean.toString(r.urgent()), Boolean.toString(r.delivery()),
                order.total().toPlainString());
        try {
            Files.writeString(file, line + System.lineSeparator(), CREATE, APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось сохранить заявку в " + file, e);
        }
    }

    @Override
    public List<PrintOrder> findAll() {
        if (Files.notExists(file)) {
            return List.of();
        }
        try (var lines = Files.lines(file)) {
            return lines.map(FileOrderRepository::parseLine).toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать " + file, e);
        }
    }

    private static PrintOrder parseLine(String line) {
        String[] fields = line.split(";", -1);
        try {
            if (fields.length != 6) {
                throw new IllegalArgumentException("Ожидалось шесть полей");
            }
            PrintRequest request = PrintRequest.parse(fields[0], Integer.parseInt(fields[1]),
                    fields[2], flag(fields[3]), flag(fields[4]));
            return new PrintOrder(request, new BigDecimal(fields[5]));
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Повреждена запись заказа", e);
        }
    }

    private static boolean flag(String value) {
        return switch (value) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException("Некорректный признак услуги");
        };
    }

    @Override
    public void clear() {
        try {
            Files.writeString(file, "", CREATE, TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось очистить " + file, e);
        }
    }
}
