package ui;

import Utils.GlobalHottestDay;
import Utils.TimePeriodUtil;
import api.WeatherApiClient;
import model.City;
import model.WeatherRecord;
import repository.CityRepository;
import repository.JdbcCityRepository;
import repository.JdbcWeatherRepository;
import repository.WeatherRepository;
import service.AnalyticsService;
import service.WeatherService;
import strategy.MeanMaxTempStrategy;
import strategy.WeatherMetricStrategy;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.ActionListener;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;
import java.util.List;

public class ConsoleMenu extends JFrame {

    private  final CityRepository cityRepository = new JdbcCityRepository();
    private final WeatherRepository weatherRepository = new JdbcWeatherRepository();
    private final WeatherService weatherService = new WeatherService(cityRepository,weatherRepository);
    private  final AnalyticsService analyticsService = new AnalyticsService(cityRepository);
    WeatherApiClient client = new WeatherApiClient(weatherService);

    private enum WindowState {
        HOME,
        INSERT_FROM_API,
        SHOW_AVAILABLE_CITIES,
        SHOW_CITY_BASIC_STATS,
        MONTHLY_STATISTICAL_ANALYSIS,
        DAY_CATEGORIZATION,
        EXTREME_DAYS,
        COMPARE_CITIES,
        CITIES_ANALYSIS
    }

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel mainContainer = new JPanel(cardLayout);
    private final JPanel availableCitiesContent = new JPanel(new GridLayout(0, 2, 10, 10));
    private final JPanel globalHottestContent = new JPanel(new GridLayout(0, 3, 10, 10));
    private JComboBox<City> basicCityComboBox;
    private JTextField basicStartDateField;
    private JTextField basicEndDateField;
    private JPanel basicResultsPanel;
    private JComboBox<City> monthlyCityComboBox;
    private JComboBox<Integer> monthlyYearComboBox;
    private JPanel monthlyResultsPanel;
    private JPanel categorizationResultsPanel;
    private JComboBox<City> categorizationCityComboBox;
    private JPanel extremeResultsPanel;
    private JComboBox<City> extremeCityComboBox;
    private JPanel compareResultsPanel;
    private JComboBox<MetricItem> compareMetricComboBox;

    private record MetricItem(String label, String unit, WeatherMetricStrategy strategy) {
        @Override
        public String toString() {
            return label;
        }
    }


    public ConsoleMenu() {
        setTitle("MeteoAnalytics");
        ImageIcon icon = new ImageIcon("icon.png");
        setIconImage(icon.getImage());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Register each screen with its enum name
        mainContainer.add(createHomePanel(), WindowState.HOME.name());
        mainContainer.add(createInsertFromApiPanel(), WindowState.INSERT_FROM_API.name());
        mainContainer.add(createAvailableCitiesPanel(), WindowState.SHOW_AVAILABLE_CITIES.name());
        mainContainer.add(createCitiesBasicStatsPanel(), WindowState.SHOW_CITY_BASIC_STATS.name());
        mainContainer.add(createMonthlyStatsPanel(), WindowState.MONTHLY_STATISTICAL_ANALYSIS.name());
        mainContainer.add(createDayCategorizationPanel(), WindowState.DAY_CATEGORIZATION.name());
        mainContainer.add(createExtremeDaysPanel(), WindowState.EXTREME_DAYS.name());
        mainContainer.add(createCompareAndRankCitiesPanel(), WindowState.COMPARE_CITIES.name());
        mainContainer.add(createGlobalHottestDaysPanel(), WindowState.CITIES_ANALYSIS.name());

        add(mainContainer);
        setCurrentState(WindowState.HOME);

        setSize(800, 600);
        setLocationRelativeTo(null); // Center window on screen

    }

    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.add(new JLabel("METEO ANALYTICS", JLabel.CENTER), BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(0, 1, 0, 10));
        buttonPanel.add(createButton(
                "Εισαγωγή δεδομένων από API",
                e -> setCurrentState(WindowState.INSERT_FROM_API)
        ));

        buttonPanel.add(createButton(
                "Εμφάνιση διαθέσιμων πόλεων",
                e -> setCurrentState(WindowState.SHOW_AVAILABLE_CITIES)));

        buttonPanel.add(createButton("Βασικά στατιστικά πόλης",
                e -> setCurrentState(WindowState.SHOW_CITY_BASIC_STATS)));

        buttonPanel.add(createButton("Μηνιαία στατιστική ανάλυση",
                e -> setCurrentState(WindowState.MONTHLY_STATISTICAL_ANALYSIS)));

        buttonPanel.add(createButton("Κατηγοριοποίηση ημερών",
                e -> setCurrentState(WindowState.DAY_CATEGORIZATION)));

        buttonPanel.add(createButton("Εντοπισμός ακραίων ημερών",
                e -> setCurrentState(WindowState.EXTREME_DAYS)));

        buttonPanel.add(createButton("Σύγκριση και κατάταξη πόλεων",
                e -> setCurrentState(WindowState.COMPARE_CITIES)));

        buttonPanel.add(createButton("Συγκεντρωτική ανάλυση πόλεων",
                e -> setCurrentState(WindowState.CITIES_ANALYSIS)));

        buttonPanel.add(createButton(
                "Έξοδος",
                e -> System.exit(0)
        ));

        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerWrapper.add(buttonPanel);
        panel.add(centerWrapper, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createInsertFromApiPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // 1. NORTH: Hold both titles in one vertical panel
        JPanel topPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        topPanel.add(new JLabel("Εισαγωγή από API", JLabel.CENTER));
        panel.add(topPanel, BorderLayout.NORTH);

        // 2. SOUTH: Single bottom panel for both buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        // 3. CENTER: Form content
        JPanel contentPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        try {
            java.util.List<City> cities = weatherService.getCities()    ;
            if (cities.isEmpty()) {
                contentPanel.add(new JLabel("Δεν υπάρχουν διαθέσιμες πόλεις"));
            } else {
                topPanel.add(new JLabel("Επιλέξτε πόλη και εύρος χρόνου", JLabel.CENTER));

                DefaultComboBoxModel<City> cityModel = new DefaultComboBoxModel<>();
                cityModel.addAll(cities);
                JComboBox<City> cityComboBox = createCityComboBox(cityModel);

                JTextField startDateField = new JTextField(10);
                JTextField endDateField = new JTextField(10);

                contentPanel.add(new JLabel("Πόλη:"));
                contentPanel.add(cityComboBox);
                contentPanel.add(new JLabel("Αρχική ημερομηνία (ΕΕΕΕ-ΜΜ-ΗΗ):"));
                contentPanel.add(startDateField);
                contentPanel.add(new JLabel("Τελική ημερομηνία (ΕΕΕΕ-ΜΜ-ΗΗ):"));
                contentPanel.add(endDateField);

                // Add Insert button to the shared bottomPanel
                bottomPanel.add(createButton("Εισαγωγή δεδομένων",
                        e -> handleInsertFromApi(
                                (City) cityComboBox.getSelectedItem(),
                                startDateField.getText(),
                                endDateField.getText()
                        )));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Σφάλμα", JOptionPane.ERROR_MESSAGE);
        }

        // Add Back button to the same bottomPanel
        return completePanel(panel, bottomPanel, contentPanel);
    }

    private JPanel completePanel(JPanel panel, JPanel bottomPanel, JPanel contentPanel) {
        bottomPanel.add(createButton("Πίσω", e -> setCurrentState(WindowState.HOME)));

        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerWrapper.add(contentPanel);

        panel.add(centerWrapper, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JComboBox<City> createCityComboBox(DefaultComboBoxModel<City> cityModel) {
        JComboBox<City> cityComboBox = new JComboBox<>(cityModel);
        cityComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof City city) {
                    setText(city.getName());
                }
                return this;
            }
        });
        return cityComboBox;
    }

    private JPanel createAvailableCitiesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // 1. NORTH: Hold both titles in one vertical panel
        JPanel topPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        topPanel.add(new JLabel("Διαθέσιμες Πόλεις", JLabel.CENTER));
        panel.add(topPanel, BorderLayout.NORTH);

        // 2. SOUTH: Single bottom panel for both buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        // Add Back button to the same bottomPanel
        return completePanel(panel, bottomPanel, availableCitiesContent);
    }

    private boolean refreshAvailableCities() {
        try {
            java.util.List<City> cities = weatherService.getCities();
            java.util.List<WeatherRecord> weatherRecordList = weatherService.getWeatherRecords();
            availableCitiesContent.removeAll();
            if (cities.isEmpty()) {
                availableCitiesContent.add(new JLabel("Δεν υπάρχουν διαθέσιμες πόλεις"));
            } else {
                 for (City city: cities) {
                     long numberOfWeatherRecords = weatherRecordList.stream().filter(wr -> wr.getCity_id() == city.getId()).count();
                     availableCitiesContent.add(new JLabel(city.getName()));
                     availableCitiesContent.add(new JLabel(numberOfWeatherRecords == 1 ? numberOfWeatherRecords +" εγγραφή" : numberOfWeatherRecords + " εγγραφές"));
                 }

            }
            availableCitiesContent.revalidate();
            availableCitiesContent.repaint();
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Σφάλμα", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean refreshGlobalHottestDays() {
        try {
            Map<City, List<WeatherRecord>> recordsByCity = weatherService.getWeatherRecordsByCity();
            List<GlobalHottestDay> globalHottestDays = analyticsService.getGlobalHottestDays(recordsByCity,10);
            globalHottestContent.removeAll();
            if (globalHottestDays.isEmpty()) {
                globalHottestContent.add(new JLabel("Δεν υπάρχουν δεδομένα"));
            } else {
                for (GlobalHottestDay ghd : globalHottestDays) {
                    globalHottestContent.add(new JLabel(ghd.cityName()));
                    globalHottestContent.add(new JLabel(ghd.date()));
                    globalHottestContent.add(new JLabel(String.format("%.2f °C", ghd.value())));
                }

            }

            globalHottestContent.revalidate();
            globalHottestContent.repaint();
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Σφάλμα", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private JPanel createCitiesBasicStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        topPanel.add(new JLabel("Βασικά στατιστικά", JLabel.CENTER));
        panel.add(topPanel, BorderLayout.NORTH);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JPanel choosingPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        JPanel resultsPanel = basicResultsPanel = new JPanel(new GridBagLayout());
        JLabel incompleteFieldsLabel = new JLabel("Συμπληρώστε όλα τα πεδία για να δείτε βασικά στατιστικά", JLabel.CENTER);
        JLabel invalidFieldLabels = new JLabel("Οι συμπληρωμένοι τύποι ημερομηνίας δεν είναι έγκυροι", JLabel.CENTER);
        resultsPanel.setVisible(false);
        java.util.List<City> cities = weatherService.getCities()    ;
        try {
            cities = weatherService.getCities();
            if (cities.isEmpty()) {
                choosingPanel.add(new JLabel("Δεν υπάρχουν διαθέσιμες πόλεις"));
            } else {
                DefaultComboBoxModel<City> cityModel = new DefaultComboBoxModel<>();
                cityModel.addAll(cities);
                JComboBox<City> cityComboBox = basicCityComboBox = createCityComboBox(cityModel);

                JTextField startDateField = basicStartDateField = new JTextField(10);
                JTextField endDateField = basicEndDateField = new JTextField(10);

                choosingPanel.add(new JLabel("Πόλη:"));
                choosingPanel.add(new JLabel("Αρχική ημερομηνία (ΕΕΕΕ-ΜΜ-ΗΗ):"));
                choosingPanel.add(new JLabel("Τελική ημερομηνία (ΕΕΕΕ-ΜΜ-ΗΗ):"));
                choosingPanel.add(cityComboBox);
                choosingPanel.add(startDateField);
                choosingPanel.add(endDateField);

                Runnable updateResultsVisibility = () -> {
                    boolean complete = cityComboBox.getSelectedItem() != null
                            && !startDateField.getText().isBlank()
                            && !endDateField.getText().isBlank();
                    boolean valid = false;
                    try {
                        valid = complete && TimePeriodUtil.isValidTimePeriod(startDateField.getText(), endDateField.getText());
                    }
                    catch (Exception e) {
                        // Do nothing
                    }
                    if (complete && valid) {
                        resultsPanel.removeAll();

                        java.util.List<WeatherRecord> selectedWeatherRecords = weatherService.getWeatherRecordsInTimePeriod(
                                (City) cityComboBox.getSelectedItem(),
                                startDateField.getText(),
                                endDateField.getText()
                        );

                        OptionalDouble meanMaxTemp = analyticsService.calculateMeanMaxTemp(selectedWeatherRecords);
                        OptionalDouble meanMinTemp = analyticsService.calculateMeanMinTemp(selectedWeatherRecords);
                        OptionalDouble maxTemp = analyticsService.calculateMaxTemp(selectedWeatherRecords);
                        OptionalDouble minTemp = analyticsService.calculateMinTemp(selectedWeatherRecords);
                        OptionalDouble precipitationSum = analyticsService.calculatePrecipitationSum(selectedWeatherRecords);
                        OptionalDouble maxWindSpeed = analyticsService.calculateWindSpeedMax(selectedWeatherRecords);


                        GridBagConstraints constraints = new GridBagConstraints();
                        constraints.anchor = GridBagConstraints.WEST;
                        constraints.insets = new Insets(2, 2, 2, 10);
                        constraints.weightx = 1;
                        addStatRow(resultsPanel, constraints, 0, new String[]{"Μέση μέγιστη ημερήσια θερμοκρασία:"}, new String[]{getOptionalText(meanMaxTemp,"°C")});
                        addStatRow(resultsPanel, constraints, 1, new String[]{"Μέση ελάχιστη ημερήσια θερμοκρασία:"}, new String[]{getOptionalText(meanMinTemp,"°C")});
                        addStatRow(resultsPanel, constraints, 2, new String[]{"Υψηλότερη καταγεγραμμένη θερμοκρασία:"}, new String[]{getOptionalText(maxTemp,"°C")});
                        addStatRow(resultsPanel, constraints, 3, new String[]{"Χαμηλότερη καταγεγραμμένη θερμοκρασία:"}, new String[]{getOptionalText(minTemp,"°C")});
                        addStatRow(resultsPanel, constraints, 4, new String[]{"Συνολικό ύψος υετού:"}, new String[]{getOptionalText(precipitationSum,"mm")});
                        addStatRow(resultsPanel, constraints, 5, new String[]{"Μέγιστη ταχύτητα ανέμου:"}, new String[]{getOptionalText(maxWindSpeed,"km/h")});


                        resultsPanel.revalidate();
                        resultsPanel.repaint();
                    }
                    resultsPanel.setVisible(complete && valid);
                    incompleteFieldsLabel.setVisible(!complete);
                    invalidFieldLabels.setVisible(complete && !valid);
                };
                DocumentListener dateListener = new DocumentListener() {
                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        updateResultsVisibility.run();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        updateResultsVisibility.run();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        updateResultsVisibility.run();
                    }
                };
                startDateField.getDocument().addDocumentListener(dateListener);
                endDateField.getDocument().addDocumentListener(dateListener);
                cityComboBox.addActionListener(e -> updateResultsVisibility.run());
                updateResultsVisibility.run();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Σφάλμα", JOptionPane.ERROR_MESSAGE);
        }

        // Add Back button to the same bottomPanel
        bottomPanel.add(createButton("Πίσω", e -> setCurrentState(WindowState.HOME)));

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        JPanel statsContent = new JPanel(new BorderLayout(0, 10));
        statsContent.add(choosingPanel, BorderLayout.NORTH);
        JPanel resultsArea = new JPanel(new BorderLayout());
        if (!cities.isEmpty()) resultsArea.add(incompleteFieldsLabel, BorderLayout.NORTH);
        if (!cities.isEmpty()) resultsArea.add(invalidFieldLabels, BorderLayout.SOUTH);
        resultsArea.add(resultsPanel, BorderLayout.CENTER);
        statsContent.add(resultsArea, BorderLayout.CENTER);
        centerWrapper.add(statsContent, BorderLayout.NORTH);

        panel.add(new JScrollPane(centerWrapper), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }
    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    private String getOptionalText(OptionalDouble d,String metric) {
        return  d.isPresent()
                ? String.format("%.2f %s", d.getAsDouble(), metric)
                : "Μη διαθέσιμo";
    }

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    private String getOptionalText(OptionalLong l) {
        return  l.isPresent()
                ? String.format("%d %s", l.getAsLong(), "ημέρες")
                : "Μη διαθέσιμo";
    }

    private void addStatRow(JPanel panel, GridBagConstraints c, int row, String[] labels, String[] values) {
        if (labels.length != values.length) {
            panel.add(new JLabel("Λανθασμένο πλήθος δεδομένων"), c);
            return;
        }
        c.gridy = row;
        c.weightx = 0.0;

        for (int i = 0; i < labels.length; i++) {
            c.gridx = i * 2;
            panel.add(new JLabel(labels[i]), c);

            c.gridx = i*2+1;
            panel.add(new JLabel(values[i]), c);
        }
    }

    private JPanel createMonthlyStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        topPanel.add(new JLabel("Μηνιαία στατιστικά", JLabel.CENTER));
        panel.add(topPanel, BorderLayout.NORTH);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JPanel choosingPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        JPanel resultsPanel = monthlyResultsPanel = new JPanel(new GridLayout(0, 1, 0, 10));
        JLabel incompleteFieldsLabel = new JLabel("Συμπληρώστε όλα τα πεδία για να δείτε μηνιαία στατιστικά", JLabel.CENTER);
        resultsPanel.setVisible(false);
        List<City> cities = new ArrayList<>();
        try {
            cities = weatherService.getCities()    ;
            if (cities.isEmpty()) {
                choosingPanel.setLayout(new BorderLayout());
                choosingPanel.add(new JLabel("Δεν υπάρχουν διαθέσιμες πόλεις", JLabel.CENTER), BorderLayout.CENTER);
            } else {
                Integer[] years = weatherService.getYearsInDatabase();
                DefaultComboBoxModel<City> cityModel = new DefaultComboBoxModel<>();
                cityModel.addAll(cities);
                JComboBox<City> cityComboBox = monthlyCityComboBox = createCityComboBox(cityModel);
                JComboBox<Integer> yearComboBox = monthlyYearComboBox = new JComboBox<>(years);
                yearComboBox.setSelectedIndex(-1);

                choosingPanel.add(new JLabel("Πόλη:"));
                choosingPanel.add(new JLabel("Έτος:"));
                choosingPanel.add(cityComboBox);
                choosingPanel.add(yearComboBox);

                Runnable updateResultsVisibility = () -> {
                    boolean complete = cityComboBox.getSelectedItem() != null
                        && yearComboBox.getSelectedItem() != null;
                    if (complete) {
                        resultsPanel.removeAll();

                        java.util.List<WeatherRecord> selectedWeatherRecords = weatherService.getWeatherRecordsInYear(
                                (City) cityComboBox.getSelectedItem(),
                                yearComboBox.getSelectedItem().toString()
                        );
                        Map<YearMonth, AnalyticsService.MonthlyStats> statsByMonth = analyticsService.calculateMonthlyStats(selectedWeatherRecords);
                        int year = (Integer) yearComboBox.getSelectedItem();
                        Locale locale = Locale.forLanguageTag("el-GR");

                        for (int month = 1; month <= 12; month++) {
                            YearMonth yearMonth = YearMonth.of(year, month);
                            String monthName = yearMonth.getMonth()
                                    .getDisplayName(TextStyle.FULL_STANDALONE, locale);

                            JPanel monthPanel = new JPanel(new GridLayout(0, 2, 5, 5));
                            monthPanel.setBorder(BorderFactory.createTitledBorder(monthName));

                            AnalyticsService.MonthlyStats stats = statsByMonth.get(yearMonth);

                            if (stats == null) {
                                monthPanel.add(new JLabel("Δεν υπάρχουν δεδομένα"));
                            } else {

                                monthPanel.add(new JLabel("Μέση μέγιστη ημερήσια θερμοκρασία:"));
                                monthPanel.add(new JLabel(getOptionalText(stats.meanMaxTemp(), "°C")));

                                monthPanel.add(new JLabel("Συνολικό μηνιαίο ύψος υετού:"));
                                monthPanel.add(new JLabel(getOptionalText(stats.precipitationSum(), "mm")));

                                monthPanel.add(new JLabel("Πλήθος θερμών ημερών:"));
                                monthPanel.add(new JLabel(getOptionalText(stats.hotDays())));
                            }

                            resultsPanel.add(monthPanel);
                        }


                        resultsPanel.revalidate();
                        resultsPanel.repaint();
                    }
                    resultsPanel.setVisible(complete);
                    incompleteFieldsLabel.setVisible(!complete);
                };
                cityComboBox.addActionListener(e -> updateResultsVisibility.run());
                yearComboBox.addActionListener(e -> updateResultsVisibility.run());
                updateResultsVisibility.run();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Σφάλμα", JOptionPane.ERROR_MESSAGE);
        }

        // Add Back button to the same bottomPanel
        bottomPanel.add(createButton("Πίσω", e -> setCurrentState(WindowState.HOME)));

        JPanel centerWrapper = new JPanel(new BorderLayout(0, 10));
        centerWrapper.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        centerWrapper.add(choosingPanel, BorderLayout.NORTH);

        JPanel resultsWrapper = new JPanel(new BorderLayout());
        resultsWrapper.add(resultsPanel, BorderLayout.NORTH);

        JPanel resultsArea = new JPanel(new BorderLayout());
        if (!cities.isEmpty()) resultsArea.add(incompleteFieldsLabel, BorderLayout.NORTH);
        resultsArea.add(resultsWrapper, BorderLayout.CENTER);

        JScrollPane scrollPane = new JScrollPane(resultsArea);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null); // Προαιρετικό: αφαιρεί το διπλό περίγραμμα

        centerWrapper.add(scrollPane, BorderLayout.CENTER);
        panel.add(centerWrapper, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createDayCategorizationPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        topPanel.add(new JLabel("Κατηγοριοποίηση ημερών", JLabel.CENTER));
        panel.add(topPanel, BorderLayout.NORTH);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JPanel choosingPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        JPanel resultsPanel = categorizationResultsPanel = new JPanel(new GridBagLayout());
        JLabel incompleteFieldsLabel = new JLabel("Επιλέξτε πόλη για να δείτε κατηγοριοποίηση ημερών", JLabel.CENTER);
        resultsPanel.setVisible(false);
        List<City> cities = new ArrayList<>();
        try {
            cities = weatherService.getCities();
            if (cities.isEmpty()) {
                choosingPanel.add(new JLabel("Δεν υπάρχουν διαθέσιμες πόλεις"));
                resultsPanel.remove(incompleteFieldsLabel);
                resultsPanel.setVisible(false);
            } else {
                DefaultComboBoxModel<City> cityModel = new DefaultComboBoxModel<>();
                cityModel.addAll(cities);
                JComboBox<City> cityComboBox = categorizationCityComboBox = createCityComboBox(cityModel);

                choosingPanel.add(new JLabel("Πόλη:"));
                choosingPanel.add(cityComboBox);

                Runnable updateResultsVisibility = () -> {
                    boolean complete = categorizationCityComboBox.getSelectedItem() != null;
                    if (complete ) {
                        resultsPanel.removeAll();

                        Object selectedItem = cityComboBox.getSelectedItem();
                        assert selectedItem != null;
                        List<WeatherRecord> selectedWeatherRecords = weatherService.getWeatherRecordsInCity(
                                (City) selectedItem
                        );

                        List<WeatherRecord> temperatureMaxRecords = selectedWeatherRecords.stream()
                                .filter(r -> r.getMaxTemperature() != null).toList();
                        List<WeatherRecord> temperatureMinRecords = selectedWeatherRecords.stream()
                                .filter(r -> r.getMinTemperature() != null).toList();
                        List<WeatherRecord> precipitationRecords = selectedWeatherRecords.stream()
                                .filter(r -> r.getPrecipitationSum() != null).toList();

                        long hotDays = analyticsService.calculateNumOfHotDays(temperatureMaxRecords);
                        long coldDays = analyticsService.calculateNumOfColdDays(temperatureMinRecords);
                        long rainyDays = analyticsService.calculateNumOfRainyDays(precipitationRecords);
                        var hotDaysCategorization = analyticsService.categorizeDays(temperatureMaxRecords,AnalyticsService.IS_HOT_DAY);
                        var coldDaysCategorization = analyticsService.categorizeDays(temperatureMinRecords,AnalyticsService.IS_COLD_DAY);
                        var rainyDaysCategorization = analyticsService.categorizeDays(precipitationRecords,AnalyticsService.IS_RAINY_DAY);



                        GridBagConstraints constraints = new GridBagConstraints();
                        constraints.anchor = GridBagConstraints.WEST;
                        constraints.insets = new Insets(2, 2, 2, 10);
                        constraints.weightx = 1;
                        addStatRow(resultsPanel, constraints, 0, new String[]{"Πλήθος θερμών ημερών", "Πλήθος μη θερμών ημερών"},
                                temperatureMaxRecords.isEmpty() ? new String[]{"Μη διαθέσιμο", "Μη διαθέσιμο"}
                                        : new String[]{String.valueOf(hotDays), String.valueOf(hotDaysCategorization.get(false))});
                        addStatRow(resultsPanel, constraints, 1, new String[]{"Πλήθος ψυχρών ημερών:", "Πλήθος μη ψυχρών ημερών"},
                                temperatureMinRecords.isEmpty() ? new String[]{"Μη διαθέσιμο", "Μη διαθέσιμο"}
                                        : new String[]{String.valueOf(coldDays), String.valueOf(coldDaysCategorization.get(false))});
                        addStatRow(resultsPanel, constraints, 2, new String[]{"Πλήθος ημερών με σημαντικό υετό:","Πλήθος ημερών χωρίς σημαντικό υετό:"},
                                precipitationRecords.isEmpty() ? new String[]{"Μη διαθέσιμο", "Μη διαθέσιμο"}
                                        : new String[]{String.valueOf(rainyDays), String.valueOf(rainyDaysCategorization.get(false))});


                        resultsPanel.revalidate();
                        resultsPanel.repaint();
                    }
                    resultsPanel.setVisible(complete);
                    incompleteFieldsLabel.setVisible(!complete);
                };
                cityComboBox.addActionListener(e -> updateResultsVisibility.run());
                updateResultsVisibility.run();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Σφάλμα", JOptionPane.ERROR_MESSAGE);
        }

        // Add Back button to the same bottomPanel
        bottomPanel.add(createButton("Πίσω", e -> setCurrentState(WindowState.HOME)));

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        JPanel statsContent = new JPanel(new BorderLayout(0, 10));
        statsContent.add(choosingPanel, BorderLayout.NORTH);
        JPanel resultsArea = new JPanel(new BorderLayout());
        if (!cities.isEmpty()) resultsArea.add(incompleteFieldsLabel, BorderLayout.NORTH);
        resultsArea.add(resultsPanel, BorderLayout.CENTER);
        statsContent.add(resultsArea, BorderLayout.CENTER);
        centerWrapper.add(statsContent, BorderLayout.NORTH);

        panel.add(new JScrollPane(centerWrapper), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createExtremeDaysPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        topPanel.add(new JLabel("Ακραίες ημέρες", JLabel.CENTER));
        panel.add(topPanel, BorderLayout.NORTH);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JPanel choosingPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        JPanel resultsPanel = extremeResultsPanel = new JPanel(new GridLayout(1,3,15,0));
        JLabel incompleteFieldsLabel = new JLabel("Επιλέξτε πόλη για να δείτε ακραίες ημέρες", JLabel.CENTER);
        resultsPanel.setVisible(false);
        List<City> cities = new ArrayList<>();
        try {
            cities = weatherService.getCities();
            if (cities.isEmpty()) {
                choosingPanel.add(new JLabel("Δεν υπάρχουν διαθέσιμες πόλεις"));
                resultsPanel.remove(incompleteFieldsLabel);
                resultsPanel.setVisible(false);
            } else {
                DefaultComboBoxModel<City> cityModel = new DefaultComboBoxModel<>();
                cityModel.addAll(cities);
                JComboBox<City> cityComboBox = extremeCityComboBox = createCityComboBox(cityModel);

                choosingPanel.add(new JLabel("Πόλη:"));
                choosingPanel.add(cityComboBox);

                Runnable updateResultsVisibility = () -> {
                    boolean complete = extremeCityComboBox.getSelectedItem() != null;
                    if (complete) {
                        resultsPanel.removeAll();

                        Object selectedItem = cityComboBox.getSelectedItem();
                        assert selectedItem != null;
                        List<WeatherRecord> selectedWeatherRecords = weatherService.getWeatherRecordsInCity(
                                (City) selectedItem
                        );

                        Map<String, String> hottestDays = analyticsService.getHottestDays(selectedWeatherRecords,5);
                        Map<String, String> coldestDays = analyticsService.getColdestDays(selectedWeatherRecords,5);
                        Map<String, String> rainiestDays = analyticsService.getRainiestDays(selectedWeatherRecords,5);

                        resultsPanel.add(createColumnPanel("Υψηλότερη Μέγιστη Θερμοκρασία", hottestDays));
                        resultsPanel.add(createColumnPanel("Χαμηλότερη Ελάχιστη Θερμοκρασία", coldestDays));
                        resultsPanel.add(createColumnPanel("Μεγαλύτερο Ύψος Υετού", rainiestDays));

                        resultsPanel.revalidate();
                        resultsPanel.repaint();
                    }
                    resultsPanel.setVisible(complete);
                    incompleteFieldsLabel.setVisible(!complete);
                };
                cityComboBox.addActionListener(e -> updateResultsVisibility.run());
                updateResultsVisibility.run();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Σφάλμα", JOptionPane.ERROR_MESSAGE);
        }

        // Add Back button to the same bottomPanel
        bottomPanel.add(createButton("Πίσω", e -> setCurrentState(WindowState.HOME)));

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        JPanel statsContent = new JPanel(new BorderLayout(0, 10));
        statsContent.add(choosingPanel, BorderLayout.NORTH);
        JPanel resultsArea = new JPanel(new BorderLayout());
        if (!cities.isEmpty()) resultsArea.add(incompleteFieldsLabel, BorderLayout.NORTH);
        resultsArea.add(resultsPanel, BorderLayout.CENTER);
        statsContent.add(resultsArea, BorderLayout.CENTER);
        centerWrapper.add(statsContent, BorderLayout.NORTH);

        panel.add(new JScrollPane(centerWrapper), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createColumnPanel(String title, Map<String, String> items) {
        JPanel columnPanel = new JPanel(new BorderLayout(0, 8));
        columnPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD));
        columnPanel.add(titleLabel, BorderLayout.NORTH);

        if (items.isEmpty()) {
            columnPanel.add(new JLabel("Δεν υπάρχουν δεδομένα", JLabel.CENTER), BorderLayout.CENTER);
            return columnPanel;
        }

        String[] columns = {"#", "Ημερομηνία", "Τιμή"};
        String[][] data = new String[items.size()][3];
        int i = 0;
        for (Map.Entry<String, String> entry : items.entrySet()) {
            data[i][0] = String.valueOf(i + 1);
            data[i][1] = entry.getKey();
            data[i][2] = entry.getValue();
            i++;
        }

        JTable table = new JTable(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table.setRowHeight(24);
        table.setShowGrid(true);
        table.setGridColor(Color.LIGHT_GRAY);
        table.setIntercellSpacing(new Dimension(6, 1)); // Padding inside cells
        table.setFocusable(false);
        table.setRowSelectionAllowed(false);
        table.getTableHeader().setReorderingAllowed(false);

        // Column widths and alignment
        table.getColumnModel().getColumn(0).setMaxWidth(30);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(75);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        tableWrapper.add(table.getTableHeader(), BorderLayout.NORTH);
        tableWrapper.add(table, BorderLayout.CENTER);

        JPanel topAlignWrapper = new JPanel(new BorderLayout());
        topAlignWrapper.add(tableWrapper, BorderLayout.NORTH);
        columnPanel.add(topAlignWrapper, BorderLayout.CENTER);

        return columnPanel;
    }

    private JPanel createColumnPanel(String title, Map<String, Double> items, String unit) {
        JPanel columnPanel = new JPanel(new BorderLayout(0, 8));
        columnPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD));
        columnPanel.add(titleLabel, BorderLayout.NORTH);

        if (items.isEmpty()) {
            columnPanel.add(new JLabel("Δεν υπάρχουν δεδομένα", JLabel.CENTER), BorderLayout.CENTER);
            return columnPanel;
        }

        String[] columns = {"#", "Πόλη", "Τιμή"};
        String[][] data = new String[items.size()][3];
        int i = 0;
        for (Map.Entry<String,Double> entry : items.entrySet()) {
            data[i][0] = String.valueOf(i + 1);
            data[i][1] = entry.getKey();
            data[i][2] = Double.isNaN(entry.getValue())
                    ? "Μη διαθέσιμο"
                    : String.format(unit.equals("ημέρες") ? "%.0f %s" : "%.2f %s", entry.getValue(), unit);
            i++;
        }

        JTable table = new JTable(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table.setRowHeight(24);
        table.setShowGrid(true);
        table.setGridColor(Color.LIGHT_GRAY);
        table.setIntercellSpacing(new Dimension(6, 1)); // Padding inside cells
        table.setFocusable(false);
        table.setRowSelectionAllowed(false);
        table.getTableHeader().setReorderingAllowed(false);

        // Column widths and alignment
        table.getColumnModel().getColumn(0).setMaxWidth(30);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(75);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        tableWrapper.add(table.getTableHeader(), BorderLayout.NORTH);
        tableWrapper.add(table, BorderLayout.CENTER);

        JPanel topAlignWrapper = new JPanel(new BorderLayout());
        topAlignWrapper.add(tableWrapper, BorderLayout.NORTH);
        columnPanel.add(topAlignWrapper, BorderLayout.CENTER);

        return columnPanel;
    }

    private JPanel createCompareAndRankCitiesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        topPanel.add(new JLabel("Ακραίες ημέρες", JLabel.CENTER));
        panel.add(topPanel, BorderLayout.NORTH);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JPanel choosingPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        JPanel resultsPanel = compareResultsPanel = new JPanel(new GridLayout(1,3,15,0));
        JLabel incompleteFieldsLabel = new JLabel("Επιλέξτε μετρική για να συγκρίνετε πόλεις", JLabel.CENTER);
        resultsPanel.setVisible(false);
        try {
            MetricItem[] metrics = {
                    new MetricItem("Μέση μέγιστη θερμοκρασία", "°C", new MeanMaxTempStrategy()),
                    new MetricItem("Συνολικό ύψος υετού", "mm", records -> records.stream()
                            .map(WeatherRecord::getPrecipitationSum)
                            .filter(Objects::nonNull)
                            .mapToDouble(Double::doubleValue)
                            .reduce(Double::sum)
                            .orElse(Double.NaN)),
                    new MetricItem("Πλήθος θερμών ημερών (≥ 30°C)", "ημέρες", analyticsService::calculateNumOfHotDaysOrNull)
            };

            JComboBox<MetricItem> metricComboBox = compareMetricComboBox = new JComboBox<>(metrics);
            metricComboBox.setSelectedIndex(-1);
            choosingPanel.add(new JLabel("Μετρική:"));
            choosingPanel.add(metricComboBox);

            Runnable updateResultsVisibility = () -> {
                boolean complete = metricComboBox.getSelectedItem() != null;
                if (complete) {
                    resultsPanel.removeAll();

                    Object selectedItem = metricComboBox.getSelectedItem();
                    assert selectedItem != null;
                    List<WeatherRecord> selectedWeatherRecords = weatherService.getWeatherRecords();

                    var compared = analyticsService.compareCities(selectedWeatherRecords,((MetricItem) selectedItem).strategy(),true);

                    resultsPanel.add(createColumnPanel(selectedItem.toString(), compared, ((MetricItem)selectedItem).unit()));

                    resultsPanel.revalidate();
                    resultsPanel.repaint();
                }
                resultsPanel.setVisible(complete);
                incompleteFieldsLabel.setVisible(!complete);
            };
            metricComboBox.addActionListener(e -> updateResultsVisibility.run());
            updateResultsVisibility.run();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Σφάλμα", JOptionPane.ERROR_MESSAGE);
        }

        // Add Back button to the same bottomPanel
        bottomPanel.add(createButton("Πίσω", e -> setCurrentState(WindowState.HOME)));

        JPanel centerWrapper = new JPanel(new BorderLayout());
        centerWrapper.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        JPanel statsContent = new JPanel(new BorderLayout(0, 10));
        statsContent.add(choosingPanel, BorderLayout.NORTH);
        JPanel resultsArea = new JPanel(new BorderLayout());
        resultsArea.add(incompleteFieldsLabel, BorderLayout.NORTH);
        resultsArea.add(resultsPanel, BorderLayout.CENTER);
        statsContent.add(resultsArea, BorderLayout.CENTER);
        centerWrapper.add(statsContent, BorderLayout.NORTH);

        panel.add(new JScrollPane(centerWrapper), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createGlobalHottestDaysPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        // 1. NORTH: Hold both titles in one vertical panel
        JPanel topPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        topPanel.add(new JLabel("Ημέρες με την υψηλότερη θερμοκρασία", JLabel.CENTER));
        panel.add(topPanel, BorderLayout.NORTH);

        // 2. SOUTH: Single bottom panel for both buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        // Add Back button to the same bottomPanel
        return completePanel(panel, bottomPanel, globalHottestContent);
    }

    private void setCurrentState(WindowState state) {
        if (state == WindowState.SHOW_AVAILABLE_CITIES && !refreshAvailableCities()) {
            return;
        }
        if (state == WindowState.CITIES_ANALYSIS && !refreshGlobalHottestDays()){
            return;
        }
        if (state == WindowState.MONTHLY_STATISTICAL_ANALYSIS) {
            refreshMonthlyYears();
        }
        if (state == WindowState.HOME) {
            resetBasicStats();
            resetMonthlyStats();
            resetCategorization();
            resetExtremeDays();
            resetCompareCities();
        }
        cardLayout.show(mainContainer, state.name());
    }

    private JButton createButton(String text, ActionListener actionListener) {
        JButton button = new JButton(text);
        button.addActionListener(actionListener);
        return button;
    }

    private void resetBasicStats(){
        if (basicCityComboBox == null) {
            return;
        }
        basicStartDateField.setText("");
        basicEndDateField.setText("");
        basicCityComboBox.setSelectedIndex(-1);
        basicResultsPanel.removeAll();
        basicResultsPanel.setVisible(false);
    }

    private void resetMonthlyStats(){
        if (monthlyCityComboBox == null) {
            return;
        }
        monthlyCityComboBox.setSelectedIndex(-1);
        refreshMonthlyYears();
        monthlyResultsPanel.removeAll();
        monthlyResultsPanel.setVisible(false);
    }

    private void refreshMonthlyYears() {
        if (monthlyYearComboBox == null) {
            return;
        }
        monthlyYearComboBox.removeAllItems();
        for (Integer y : weatherService.getYearsInDatabase()) {
            monthlyYearComboBox.addItem(y);
        }
        monthlyYearComboBox.setSelectedIndex(-1);
    }

    private void resetCategorization(){
        if (categorizationCityComboBox == null) {
            return;
        }
        categorizationCityComboBox.setSelectedIndex(-1);
        categorizationResultsPanel.removeAll();
        categorizationResultsPanel.setVisible(false);
    }

    private void resetExtremeDays(){
        if (extremeCityComboBox == null) {
            return;
        }
        extremeCityComboBox.setSelectedIndex(-1);
        extremeResultsPanel.removeAll();
        extremeResultsPanel.setVisible(false);
    }

    private void resetCompareCities(){
        if (compareMetricComboBox == null) {
            return;
        }
        compareMetricComboBox.setSelectedIndex(-1);
        compareResultsPanel.removeAll();
        compareResultsPanel.setVisible(false);
    }

    private void handleInsertFromApi(City city, String startDate, String endDate) {
        if (city == null || startDate == null || startDate.isBlank() || endDate == null || endDate.isBlank()) {
            JOptionPane.showMessageDialog(this,"Συμπληρώστε όλα τα πεδία","Σφάλμα",JOptionPane.ERROR_MESSAGE);
            return;
        }
        try{

            boolean isValid = TimePeriodUtil.isValidTimePeriod(startDate,endDate);
            if (!isValid){
                JOptionPane.showMessageDialog(this,"Σφάλμα με τις ημερομηνίες","Σφάλμα",JOptionPane.ERROR_MESSAGE);
                                return;
            }
            client.fetchAndSaveWeather(city, startDate, endDate);
            JOptionPane.showMessageDialog(this,"Τα δεδομένα προστέθηκαν με επιτυχία","Επιτυχία",JOptionPane.INFORMATION_MESSAGE);
        }
        catch (Exception e){
            JOptionPane.showMessageDialog(this,e.getMessage(),"Σφάλμα",JOptionPane.ERROR_MESSAGE);
        }

    }
}