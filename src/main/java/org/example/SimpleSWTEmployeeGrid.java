package org.example;
import org.eclipse.swt.*;
import org.eclipse.swt.layout.*;
import org.eclipse.swt.widgets.*;

import java.util.*;
import java.util.List;


public class SimpleSWTEmployeeGrid {
    private Table table;
    private List<Employee> employees = new ArrayList<>();

    // База данных городов по странам
    private static final Map<String, String[]> CITIES_BY_COUNTRY = new HashMap<>();
    // База данных стран по городам (для обратного поиска)
    private static final Map<String, String> COUNTRY_BY_CITY = new HashMap<>();

    static {
        // Заполняем города по странам
        String[] russiaCities = {"", "Москва", "Санкт-Петербург", "Новосибирск", "Екатеринбург", "Казань"};
        String[] usaCities = {"", "Нью-Йорк", "Лос-Анджелес", "Чикаго", "Хьюстон", "Майами"};
        String[] germanyCities = {"", "Берлин", "Мюнхен", "Гамбург", "Кёльн", "Франкфурт"};
        String[] franceCities = {"", "Париж", "Марсель", "Лион", "Тулуза", "Ницца"};
        String[] ukCities = {"", "Лондон", "Манчестер", "Бирмингем", "Ливерпуль", "Глазго"};
        String[] japanCities = {"", "Токио", "Осака", "Киото", "Иокогама", "Нагоя"};

        CITIES_BY_COUNTRY.put("Россия", russiaCities);
        CITIES_BY_COUNTRY.put("США", usaCities);
        CITIES_BY_COUNTRY.put("Германия", germanyCities);
        CITIES_BY_COUNTRY.put("Франция", franceCities);
        CITIES_BY_COUNTRY.put("Великобритания", ukCities);
        CITIES_BY_COUNTRY.put("Япония", japanCities);
        CITIES_BY_COUNTRY.put("", new String[]{""});

        // Заполняем обратную карту город -> страна
        fillCountryByCityMap("Россия", russiaCities);
        fillCountryByCityMap("США", usaCities);
        fillCountryByCityMap("Германия", germanyCities);
        fillCountryByCityMap("Франция", franceCities);
        fillCountryByCityMap("Великобритания", ukCities);
        fillCountryByCityMap("Япония", japanCities);
    }

    private static void fillCountryByCityMap(String country, String[] cities) {
        for (String city : cities) {
            if (!city.isEmpty()) {
                COUNTRY_BY_CITY.put(city, country);
            }
        }
    }

    // Метод для получения всех городов из базы
    private static String[] getAllCities() {
        Set<String> allCitiesSet = new TreeSet<>();
        for (String[] cities : CITIES_BY_COUNTRY.values()) {
            for (String city : cities) {
                if (!city.isEmpty()) {
                    allCitiesSet.add(city);
                }
            }
        }
        // Добавляем пустое значение в начало
        List<String> allCities = new ArrayList<>();
        allCities.add("");
        allCities.addAll(allCitiesSet);
        return allCities.toArray(new String[0]);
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
        // При добавлении нового сотрудника показываем ВСЕ города
        cityCombo.setItems(getAllCities());
        cityCombo.select(0);

        // Обработчик изменения страны - фильтруем города
        countryCombo.addListener(SWT.Selection, e -> {
            String selectedCountry = countryCombo.getText();
            if (selectedCountry.isEmpty()) {
                // Если страна не выбрана, показываем все города
                cityCombo.setItems(getAllCities());
            } else {
                // Если выбрана конкретная страна, показываем только ее города
                String[] cities = CITIES_BY_COUNTRY.getOrDefault(selectedCountry, new String[]{""});
                cityCombo.setItems(cities);
            }
            cityCombo.select(0);
        });

        // Обработчик изменения города - автоматически заполняем страну
        cityCombo.addListener(SWT.Selection, e -> {
            String selectedCity = cityCombo.getText();
            if (!selectedCity.isEmpty()) {
                String country = COUNTRY_BY_CITY.get(selectedCity);
                if (country != null) {
                    countryCombo.setText(country);

                    // После установки страны обновляем список городов для этой страны
                    String[] cities = CITIES_BY_COUNTRY.getOrDefault(country, new String[]{""});
                    cityCombo.setItems(cities);
                    cityCombo.setText(selectedCity); // Восстанавливаем выбранный город
                }
            } else {
                // Если город сброшен, сбрасываем страну и показываем все города
                countryCombo.select(0);
                cityCombo.setItems(getAllCities());
            }
        });

        Composite buttons = new Composite(dialog, SWT.NONE);
        buttons.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));
        buttons.setLayout(new GridLayout(2, true));

        Button okButton = new Button(buttons, SWT.PUSH);
        okButton.setText("OK");
        okButton.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
        okButton.addListener(SWT.Selection, e -> {
            if (nameText.getText().trim().isEmpty()) {
                MessageBox mb = new MessageBox(dialog, SWT.ICON_WARNING | SWT.OK);
                mb.setText("Предупреждение");
                mb.setMessage("Пожалуйста, введите имя сотрудника");
                mb.open();
                return;
            }

            Employee newEmp = new Employee(
                    nameText.getText().trim(),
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

        // При редактировании используем ту же логику, что и при добавлении
        if (emp.country.isEmpty()) {
            // Если страна не указана, показываем все города
            cityCombo.setItems(getAllCities());
        } else {
            // Если страна указана, показываем города только для этой страны
            String[] cities = CITIES_BY_COUNTRY.getOrDefault(emp.country, new String[]{""});
            cityCombo.setItems(cities);
        }

        if (!emp.city.isEmpty()) {
            cityCombo.setText(emp.city);
        } else {
            cityCombo.select(0);
        }

        // Обработчик изменения страны
        countryCombo.addListener(SWT.Selection, e -> {
            String selectedCountry = countryCombo.getText();
            if (selectedCountry.isEmpty()) {
                cityCombo.setItems(getAllCities());
            } else {
                String[] cities = CITIES_BY_COUNTRY.getOrDefault(selectedCountry, new String[]{""});
                cityCombo.setItems(cities);
            }
            cityCombo.select(0);
        });

        // Обработчик изменения города
        cityCombo.addListener(SWT.Selection, e -> {
            String selectedCity = cityCombo.getText();
            if (!selectedCity.isEmpty()) {
                String country = COUNTRY_BY_CITY.get(selectedCity);
                if (country != null) {
                    countryCombo.setText(country);

                    // Обновляем список городов для выбранной страны
                    String[] cities = CITIES_BY_COUNTRY.getOrDefault(country, new String[]{""});
                    cityCombo.setItems(cities);
                    cityCombo.setText(selectedCity);
                }
            } else {
                countryCombo.select(0);
                cityCombo.setItems(getAllCities());
            }
        });

        Composite buttons = new Composite(dialog, SWT.NONE);
        buttons.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 2, 1));
        buttons.setLayout(new GridLayout(2, true));

        Button okButton = new Button(buttons, SWT.PUSH);
        okButton.setText("OK");
        okButton.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false));
        okButton.addListener(SWT.Selection, e -> {
            if (nameText.getText().trim().isEmpty()) {
                MessageBox mb = new MessageBox(dialog, SWT.ICON_WARNING | SWT.OK);
                mb.setText("Предупреждение");
                mb.setMessage("Пожалуйста, введите имя сотрудника");
                mb.open();
                return;
            }

            emp.name = nameText.getText().trim();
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
        employees.add(new Employee("John Smith", "Мужской", "США", "Нью-Йорк"));
        employees.add(new Employee("Hans Müller", "Мужской", "Германия", "Берлин"));
        employees.add(new Employee("Pierre Dubois", "Мужской", "Франция", "Париж"));
        employees.add(new Employee("Новый сотрудник", "", "", ""));
    }
}