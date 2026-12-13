import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        try {
            // 1. ЗАГРУЗКА ДАННЫХ ИЗ БД
            CustomerDAO customerDAO = new CustomerDAO();
            ComponentDAO componentDAO = new ComponentDAO();

            List<Customer> customersList = customerDAO.findAll();
            List<Component> componentsList = componentDAO.findAll();

            Map<Integer, Customer> customers = new java.util.LinkedHashMap<>();
            for (Customer c : customersList) customers.put(c.getIdCustomer(), c);

            Map<Integer, Component> components = new java.util.LinkedHashMap<>();
            for (Component c : componentsList) components.put(c.getIdComponent(), c);

            List<Order> orders = new ArrayList<>();
            Order order1 = new Order(1, LocalDate.parse("2026-10-10"), LocalDate.parse("2026-10-25"),
                    "В производстве", "Информационный сенсорный киоск", customers.get(1));
            order1.addComponent(components.get(101), 2);
            order1.addComponent(components.get(102), 2);
            order1.addComponent(components.get(104), 10);
            orders.add(order1);

            Order order2 = customers.get(2).registerProductionOrder(
                    orders,
                    "Двусторонний выставочный стенд с интерактивной витриной",
                    LocalDate.parse("2026-10-12"), 16
            );
            order2.addComponent(components.get(101), 4);
            order2.addComponent(components.get(103), 4);
            order2.addComponent(components.get(105), 2);
            System.out.println("Новый заказ: " + order2);

            Map<Integer, Integer> stockMap = new HashMap<>();
            for (Map.Entry<Integer, Component> entry : components.entrySet()) {
                stockMap.put(entry.getKey(), entry.getValue().getStockQuantity());
            }

            CostCalculationStrategy costStrategy = new StandardCostStrategy();
            List<Map<String, Integer>> totalDeficits = new ArrayList<>();
            double totalBatchCost = 0.0;
            for (Order order : orders) {
                totalDeficits.addAll(order.checkMaterialsDeficit(stockMap, costStrategy));
                totalBatchCost += order.getTotalCost();
            }
            System.out.println("Себестоимость: " + (Math.round(totalBatchCost * 100.0) / 100.0));
            System.out.println("Дефицит: " + totalDeficits);

            Employee qcSpecialist = new Employee(2, "Кузнецов К.К.", "Специалист ОТК", "+79004445566",
                    "kuznetsov@mail.ru", LocalDate.parse("2024-01-15"));
            Operation qcOperation = new Operation(1, "Приёмочные испытания", LocalDate.parse("2026-10-20"),
                    LocalDate.parse("2026-10-21"), "Завершена", 8.0, qcSpecialist, order1);

            qcOperation.addDefect(new HardwareDefect(1, "Люфт крепления экрана", "Критический",
                    LocalDate.parse("2026-10-20"), LocalDate.parse("2026-10-21"), "Устранён", qcSpecialist, qcOperation));
            qcOperation.addDefect(new SoftwareDefect(2, "Зависание цикла автозапуска", "Значительный",
                    LocalDate.parse("2026-10-20"), LocalDate.parse("2026-10-21"), "Устранён", qcSpecialist, qcOperation));
            qcOperation.addDefect(new HardwareDefect(3, "Повреждение изоляции шлейфа", "Незначительный",
                    LocalDate.parse("2026-10-21"), LocalDate.parse("2026-10-21"), "Устранён", qcSpecialist, qcOperation));
            qcOperation.addDefect(new SoftwareDefect(4, "Ошибка отрисовки шрифта в меню", "Незначительный",
                    LocalDate.parse("2026-10-21"), null, "Открыт", qcSpecialist, qcOperation));

            Map<String, Object> qcStats = qcOperation.analyzeDefectStatistics(10);
            System.out.println("Статистика дефектов: " + qcStats);
            // T-02: Негативный тест
            System.out.println("\n=== T-02: Негативный тест (plannedDays = -5) ===");
            try {
                customers.get(2).registerProductionOrder(
                        orders,
                        "Тестовый заказ",
                        LocalDate.parse("2026-10-12"), -5
                );
                System.out.println("ОШИБКА: исключение не было выброшено");
            } catch (IllegalArgumentException e) {
                System.out.println("T-02 пройден: " + e.getMessage());
            }

            // 3. СОХРАНЕНИЕ РЕЗУЛЬТАТОВ В БД
            OrderDAO orderDAO = new OrderDAO();
            int newId = orderDAO.save(order2);
            order2.setIdOrder(newId);
            System.out.println("Заказ сохранён в БД с id=" + newId);

            ComponentDAO compDao = new ComponentDAO();
            for (Map.Entry<Integer, Integer> entry : stockMap.entrySet()) {
                compDao.updateStock(entry.getKey(), entry.getValue());
            }
            System.out.println("Данные успешно сохранены в PostgreSQL!");

        } catch (SQLException e) {
            System.err.println("Ошибка БД: " + e.getMessage());
            e.printStackTrace();
        }
    }
}