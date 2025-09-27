package org.example;

import org.eclipse.swt.*;
import org.eclipse.swt.layout.*;
import org.eclipse.swt.widgets.*;
import java.util.List;
import java.util.ArrayList;

public class SimpleSWTEmployeeGrid {
    private Table table;
    private final List<Employee> employees = new ArrayList<>();

    public static class Employee {
        public String name;
        public String gender;
        public String country;

        public Employee(String name, String gender, String country) {
            this.name = name;
            this.gender = gender;
            this.country = country;
        }
    }

    public static void main(String[] args) {
        Display display = new Display();
        Shell shell = new Shell(display);
        shell.setLayout(new GridLayout(1, false));

        new SimpleSWTEmployeeGrid().createContent(shell);

        shell.setSize(600, 400);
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
        // Создаем таблицу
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
        countryColumn.setWidth(150);

        initializeSampleData();
        refreshTable();
        createButtons(parent);
    }

    private void refreshTable() {
        table.removeAll();

        for (Employee emp : employees) {
            TableItem item = new TableItem(table, SWT.NONE);
            item.setText(0, emp.name);
            item.setText(1, emp.gender.isEmpty() ? "[не указан]" : emp.gender);
            item.setText(2, emp.country.isEmpty() ? "[не указана]" : emp.country);
            item.setData(emp);
        }
    }

    private void createButtons(Composite parent) {
        Composite buttonComposite = new Composite(parent, SWT.NONE);
        buttonComposite.setLayout(new GridLayout(3, false));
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
        // Пустое значение первым
        genderCombo.setItems("", "Мужской", "Женский");
        genderCombo.select(0);

        new Label(dialog, SWT.NONE).setText("Страна:");
        Combo countryCombo = new Combo(dialog, SWT.DROP_DOWN | SWT.READ_ONLY);
        // Пустое значение первым
        countryCombo.setItems("", "Россия", "США", "Германия", "Франция", "Великобритания", "Япония");
        countryCombo.select(0);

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
                    countryCombo.getText()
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
        // Устанавливаем текущее значение или пустое
        if (!emp.gender.isEmpty()) {
            genderCombo.setText(emp.gender);
        } else {
            genderCombo.select(0);
        }

        new Label(dialog, SWT.NONE).setText("Страна:");
        Combo countryCombo = new Combo(dialog, SWT.DROP_DOWN | SWT.READ_ONLY);
        countryCombo.setItems("", "Россия", "США", "Германия", "Франция", "Великобритания", "Япония");
        // Устанавливаем текущее значение или пустое
        if (!emp.country.isEmpty()) {
            countryCombo.setText(emp.country);
        } else {
            countryCombo.select(0);
        }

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
        employees.add(new Employee("Иван Петров", "Мужской", "Россия"));
        employees.add(new Employee("Мария Сидорова", "Женский", ""));
        employees.add(new Employee("John Smith", "", "США"));
        employees.add(new Employee("Новый сотрудник", "", ""));
    }
}