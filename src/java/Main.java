import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args) throws SQLException {
        // 1. ЗАГРУЗКА ДАННЫХ ИЗ БД
        CustomerDAO customerDAO = new CustomerDAO();
        ComponentDAO componentDAO = new ComponentDAO();
        OrderDAO orderDAO = new OrderDAO();
        DefectDAO defectDAO = new DefectDAO();
        List<Customer> customersList = customerDAO.findAll();
        List<Component> componentsList = componentDAO.findAll();
        Map<Integer, Customer> customers = new java.util.LinkedHashMap<>();
        for (Customer c : customersList) customers.put(c.getIdCustomer(), c);
        Map<Integer, Component> components = new java.util.LinkedHashMap<>();
        for (Component c : componentsList) components.put(c.getIdComponent(), c);
        List<Order> orders = new ArrayList<>();

        // Заказ №1 загружается из БД
        Order order1 = orderDAO.findById(1, customers, components);
        orders.add(order1);

        // T-01: регистрация нового заказа
        Order order2 = customers.get(2).registerProductionOrder(
                orders,
                "Двусторонний выставочный стенд с интерактивной витриной",
                LocalDate.parse("2026-10-12"), 16
        );
        order2.addComponent(components.get(101), 4);
        order2.addComponent(components.get(103), 4);
        order2.addComponent(components.get(105), 2);
        System.out.println("Новый заказ: " + order2);

        // Алгоритм 1: проверка дефицита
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

        // T-04: дефекты загружаются из БД
        List<Defect> defects = defectDAO.findByOperationId(1);
        Employee qcSpecialist = new Employee(2, "Кузнецов К.К.", "Специалист ОТК", "+79004445566",
                "kuznetsov@mail.ru", LocalDate.parse("2024-01-15"));
        Operation qcOperation = new Operation(1, "Приёмочные испытания", LocalDate.parse("2026-10-20"),
                LocalDate.parse("2026-10-21"), "Завершена", 8.0, qcSpecialist, order1);
        for (Defect defect : defects) {
            qcOperation.addDefect(defect);
        }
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

        // T-05: проверка полного отката транзакции
        System.out.println("\n=== T-05: Проверка отката транзакции ===");
        try {
            Order badOrder = customers.get(2).registerProductionOrder(
                    orders, "Тест отката", LocalDate.parse("2026-10-15"), 10);
            badOrder.addComponent(components.get(101), -1);
            orderDAO.saveWithStock(badOrder, stockMap);
            System.out.println("ОШИБКА: транзакция не откатилась");
        } catch (SQLException e) {
            System.out.println("T-05 пройден: транзакция откатилась — " + e.getMessage());
        }

        // 3. СОХРАНЕНИЕ РЕЗУЛЬТАТОВ В БД (единая транзакция)
        int newId = orderDAO.saveWithStock(order2, stockMap);
        order2.setIdOrder(newId);
        System.out.println("Заказ сохранён в БД с id=" + newId);
        System.out.println("Остатки обновлены в БД");
        System.out.println("Данные успешно сохранены в PostgreSQL!");
    }
}