package org.example;
import org.eclipse.swt.*;
import org.eclipse.swt.layout.*;
import org.eclipse.swt.widgets.*;

import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

public class SimpleSWTEmployeeGrid {
    private Table table;
    private List<Employee> employees = new ArrayList<>();

    // База данных городов по странам
    private static final Map<String, String[]> CITIES_BY_COUNTRY = new HashMap<>();
    static {
        CITIES_BY_COUNTRY.put("Россия", new String[]{"", "Москва", "Санкт-Петербург", "Новосибирск", "Екатеринбург", "Казань"});
        CITIES_BY_COUNTRY.put("США", new String[]{"", "Нью-Йорк", "Лос-Анджелес", "Чикаго", "Хьюстон", "Майами"});
        CITIES_BY_COUNTRY.put("Германия", new String[]{"", "Берлин", "Мюнхен", "Гамбург", "Кёльн", "Франкфурт"});
        CITIES_BY_COUNTRY.put("Франция", new String[]{"", "Париж", "Марсель", "Лион", "Тулуза", "Ницца"});
        CITIES_BY_COUNTRY.put("Великобритания", new String[]{"", "Лондон", "Манчестер", "Бирмингем", "Ливерпуль", "Глазго"});
        CITIES_BY_COUNTRY.put("Япония", new String[]{"", "Токио", "Осака", "Киото", "Иокогама", "Нагоя"});
        CITIES_BY_COUNTRY.put("", new String[]{""}); // Для пустой страны
    }

    public static class Employee {
        public String name;
        public String gender;
        public String country;
        public String city;

        public Employee(String name, String gender, String country, String city) {
            this.name = name;
            this.gender = gender;
            this.country = country;
            this.city = city;
        }
    }

    public static void main(String[] args) {
        Display display = new Display();
        Shell shell = new Shell(display);
        shell.setLayout(new GridLayout(1, false));

        new SimpleSWTEmployeeGrid().createContent(shell);

        shell.setSize(700, 400);
        shell.setText("Список сотрудников");
        shell.open();

        while (!shell.isDisposed()) {
            if (!display.readAndDispatch()) {
                display.sleep();
            }
        }
        display.dispose();
    }

    public void createContent(Composite parent) {
        table = new Table(parent, SWT.BORDER | SWT.FULL_SELECTION | SWT.MULTI);
        table.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
        table.setHeaderVisible(true);
        table.setLinesVisible(true);

        // Создаем колонки
        TableColumn nameColumn = new TableColumn(table, SWT.NONE);
        nameColumn.setText("Имя");
        nameColumn.setWidth(150);

        TableColumn genderColumn = new TableColumn(table, SWT.NONE);
        genderColumn.setText("Пол");
        genderColumn.setWidth(100);

        TableColumn countryColumn = new TableColumn(table, SWT.NONE);
        countryColumn.setText("Страна");
        countryColumn.setWidth(120);

        TableColumn cityColumn = new TableColumn(table, SWT.NONE);
        cityColumn.setText("Город");
        cityColumn.setWidth(150);

        // Добавляем начальные данные
        initializeSampleData();
        refreshTable();

        // Создаем кнопки для управления
        createButtons(parent);
    }

    private void refreshTable() {
        table.removeAll();

        for (Employee emp : employees) {
            TableItem item = new TableItem(table, SWT.NONE);
            item.setText(0, emp.name);
            item.setText(1, emp.gender.isEmpty() ? "[не указан]" : emp.gender);
            item.setText(2, emp.country.isEmpty() ? "[не указана]" : emp.country);
            item.setText(3, emp.city.isEmpty() ? "[не указан]" : emp.city);
            item.setData(emp);
        }

        // Обновляем ширину колонок после добавления данных
        for (TableColumn column : table.getColumns()) {
            column.pack();
        }
    }

    private void createButtons(Composite parent) {
        Composite buttonComposite = new Composite(parent, SWT.NONE);
        buttonComposite.setLayout(new GridLayout(4, false));
        buttonComposite.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

        Button addButton = new Button(buttonComposite, SWT.PUSH);
        addButton.setText("Добавить сотрудника");
        addButton.addListener(SWT.Selection, e -> showAddDialog());

        Button editButton = new Button(buttonComposite, SWT.PUSH);
        editButton.setText("Редактировать");
        editButton.addListener(SWT.Selection, e -> {
            if (table.getSelectionIndex() != -1) {
                showEditDialog(table.getSelectionIndex());
            }
        });

        Button removeButton = new Button(buttonComposite, SWT.PUSH);
        removeButton.setText("Удалить");
        removeButton.addListener(SWT.Selection, e -> {
            int index = table.getSelectionIndex();
            if (index != -1) {
                employees.remove(index);
                refreshTable();
            }
        });

        Button refreshButton = new Button(buttonComposite, SWT.PUSH);
        refreshButton.setText("Обновить");
        refreshButton.addListener(SWT.Selection, e -> refreshTable());
    }

    private void showAddDialog() {
        Shell dialog = new Shell(Display.getCurrent(), SWT.DIALOG_TRIM | SWT.APPLICATION_MODAL);
        dialog.setLayout(new GridLayout(2, false));
        dialog.setText("Добавить сотрудника");

        new Label(dialog, SWT.NONE).setText("Имя:");
        Text nameText = new Text(dialog, SWT.BORDER);
        nameText.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

        new Label(dialog, SWT.NONE).setText("Пол:");
        Combo genderCombo = new Combo(dialog, SWT.DROP_DOWN | SWT.READ_ONLY);
        genderCombo.setItems("", "Мужской", "Женский");
        genderCombo.select(0);

        new Label(dialog, SWT.NONE).setText("Страна:");
        Combo countryCombo = new Combo(dialog, SWT.DROP_DOWN | SWT.READ_ONLY);
        countryCombo.setItems("", "Россия", "США", "Германия", "Франция", "Великобритания", "Япония");
        countryCombo.select(0);

        new Label(dialog, SWT.NONE).setText("Город:");
        Combo cityCombo = new Combo(dialog, SWT.DROP_DOWN | SWT.READ_ONLY);
        cityCombo.setItems(CITIES_BY_COUNTRY.get(""));
        cityCombo.select(0);

        // Обработчик изменения страны
        countryCombo.addListener(SWT.Selection, e -> {
            String selectedCountry = countryCombo.getText();
            String[] cities = CITIES_BY_COUNTRY.getOrDefault(selectedCountry, new String[]{""});
            cityCombo.setItems(cities);
            cityCombo.select(0);
        });

        Composite buttons = new Composite(dialog, SWT.NONE);
        buttons.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));
        buttons.setLayout(new GridLayout(2, true));

        Button okButton = new Button(buttons, SWT.PUSH);
        okButton.setText("OK");
        okButton.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
        okButton.addListener(SWT.Selection, e -> {
            Employee newEmp = new Employee(
                    nameText.getText(),
                    genderCombo.getText(),
                    countryCombo.getText(),
                    cityCombo.getText()
            );
            employees.add(newEmp);
            refreshTable();
            dialog.close();
        });

        Button cancelButton = new Button(buttons, SWT.PUSH);
        cancelButton.setText("Отмена");
        cancelButton.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
        cancelButton.addListener(SWT.Selection, e -> dialog.close());

        dialog.pack();
        dialog.open();
    }

    private void showEditDialog(int index) {
        Employee emp = employees.get(index);

        Shell dialog = new Shell(Display.getCurrent(), SWT.DIALOG_TRIM | SWT.APPLICATION_MODAL);
        dialog.setLayout(new GridLayout(2, false));
        dialog.setText("Редактировать сотрудника");

        new Label(dialog, SWT.NONE).setText("Имя:");
        Text nameText = new Text(dialog, SWT.BORDER);
        nameText.setText(emp.name);
        nameText.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));

        new Label(dialog, SWT.NONE).setText("Пол:");
        Combo genderCombo = new Combo(dialog, SWT.DROP_DOWN | SWT.READ_ONLY);
        genderCombo.setItems("", "Мужской", "Женский");
        if (!emp.gender.isEmpty()) {
            genderCombo.setText(emp.gender);
        } else {
            genderCombo.select(0);
        }

        new Label(dialog, SWT.NONE).setText("Страна:");
        Combo countryCombo = new Combo(dialog, SWT.DROP_DOWN | SWT.READ_ONLY);
        countryCombo.setItems("", "Россия", "США", "Германия", "Франция", "Великобритания", "Япония");
        if (!emp.country.isEmpty()) {
            countryCombo.setText(emp.country);
        } else {
            countryCombo.select(0);
        }

        new Label(dialog, SWT.NONE).setText("Город:");
        Combo cityCombo = new Combo(dialog, SWT.DROP_DOWN | SWT.READ_ONLY);
        // Устанавливаем города для текущей страны
        String[] cities = CITIES_BY_COUNTRY.getOrDefault(emp.country, new String[]{""});
        cityCombo.setItems(cities);
        if (!emp.city.isEmpty()) {
            cityCombo.setText(emp.city);
        } else {
            cityCombo.select(0);
        }

        // Обработчик изменения страны
        countryCombo.addListener(SWT.Selection, e -> {
            String selectedCountry = countryCombo.getText();
            String[] updatedCities = CITIES_BY_COUNTRY.getOrDefault(selectedCountry, new String[]{""});
            cityCombo.setItems(updatedCities);
            cityCombo.select(0);
        });

        Composite buttons = new Composite(dialog, SWT.NONE);
        buttons.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));
        buttons.setLayout(new GridLayout(2, true));

        Button okButton = new Button(buttons, SWT.PUSH);
        okButton.setText("OK");
        okButton.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
        okButton.addListener(SWT.Selection, e -> {
            emp.name = nameText.getText();
            emp.gender = genderCombo.getText();
            emp.country = countryCombo.getText();
            emp.city = cityCombo.getText();
            refreshTable();
            dialog.close();
        });

        Button cancelButton = new Button(buttons, SWT.PUSH);
        cancelButton.setText("Отмена");
        cancelButton.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
        cancelButton.addListener(SWT.Selection, e -> dialog.close());

        dialog.pack();
        dialog.open();
    }

    private void initializeSampleData() {
        employees.add(new Employee("Иван Петров", "Мужской", "Россия", "Москва"));
        employees.add(new Employee("Мария Сидорова", "Женский", "Россия", "Санкт-Петербург"));
        employees.add(new Employee("John Smith", "", "США", "Нью-Йорк"));
        employees.add(new Employee("Hans Müller", "Мужской", "Германия", "Берлин"));
        employees.add(new Employee("Pierre Dubois", "Мужской", "Франция", "Париж"));
        employees.add(new Employee("Новый сотрудник", "", "", ""));
    }

    // Вспомогательный метод для получения городов по стране
    private String[] getCitiesForCountry(String country) {
        return CITIES_BY_COUNTRY.getOrDefault(country, new String[]{""});
    }
}