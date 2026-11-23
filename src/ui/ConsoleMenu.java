package ui;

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

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public class ConsoleMenu extends JFrame {

    private  final CityRepository cityRepository = new JdbcCityRepository();
    private final WeatherRepository weatherRepository = new JdbcWeatherRepository();
    private final WeatherService weatherService = new WeatherService(cityRepository,weatherRepository);
    private  final AnalyticsService analyticsService = new AnalyticsService();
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
    private JComboBox<City> basicCityComboBox;
    private JTextField basicStartDateField;
    private JTextField basicEndDateField;
    private JPanel basicResultsPanel;
    private JComboBox<City> monthlyCityComboBox;
    private JComboBox<Integer> monthlyYearComboBox;
    private JPanel monthlyResultsPanel;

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
        bottomPanel.add(createButton("Πίσω", e -> setCurrentState(WindowState.HOME)));

        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerWrapper.add(availableCitiesContent);

        panel.add(centerWrapper, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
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
        try {
            java.util.List<City> cities = weatherService.getCities()    ;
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
                        // Do noting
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
                        addStatRow(resultsPanel, constraints, 0, "Μέση μέγιστη ημερήσια θερμοκρασία:", getOptionalText(meanMaxTemp,"°C"));
                        addStatRow(resultsPanel, constraints, 1, "Μέση ελάχιστη ημερήσια θερμοκρασία:", getOptionalText(meanMinTemp,"°C"));
                        addStatRow(resultsPanel, constraints, 2, "Υψηλότερη καταγεγραμμένη θερμοκρασία:", getOptionalText(maxTemp,"°C"));
                        addStatRow(resultsPanel, constraints, 3, "Χαμηλότερη καταγεγραμμένη θερμοκρασία:", getOptionalText(minTemp,"°C"));
                        addStatRow(resultsPanel, constraints, 4, "Συνολικό ύψος υετού:", getOptionalText(precipitationSum,"mm"));
                        addStatRow(resultsPanel, constraints, 5, "Μέγιστη ταχύτητα ανέμου:", getOptionalText(maxWindSpeed,"km/h"));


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
        resultsArea.add(incompleteFieldsLabel, BorderLayout.NORTH);
        resultsArea.add(invalidFieldLabels, BorderLayout.SOUTH);
        resultsArea.add(resultsPanel, BorderLayout.CENTER);
        statsContent.add(resultsArea, BorderLayout.CENTER);
        centerWrapper.add(statsContent, BorderLayout.NORTH);

        panel.add(new JScrollPane(centerWrapper), BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        return panel;
    }

    private String getOptionalText(OptionalDouble optionalDouble,String metric) {
        return  optionalDouble.isPresent()
                ? String.format("%.2f %s", optionalDouble.getAsDouble(), metric)
                : "Μη διαθέσιμo";
    }

    private void addStatRow(JPanel panel, GridBagConstraints c, int row, String label, String value) {
        c.gridy = row;
        c.weightx = 0.0;

        c.gridx = 0;
        panel.add(new JLabel(label), c);

        c.gridx = 1;
        panel.add(new JLabel(value), c);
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
        try {
            java.util.List<City> cities = weatherService.getCities()    ;
            if (cities.isEmpty()) {
                choosingPanel.setLayout(new BorderLayout());
                choosingPanel.add(new JLabel("Δεν υπάρχουν διαθέσιμες πόλεις", JLabel.CENTER), BorderLayout.CENTER);
            } else {
                Integer[] years = getAllYearsUntil1980();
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
                        Map<YearMonth, List<WeatherRecord>> recordsByMonth = selectedWeatherRecords.stream()
                                .collect(Collectors.groupingBy(
                                        record ->YearMonth.from(record.getDate()),
                                        TreeMap::new, // Προαιρετικό: κρατάει τους μήνες σε σειρά (JANUARY -> DECEMBER)
                                        Collectors.toList()
                                ));
                        if (recordsByMonth.isEmpty()) {
                            resultsPanel.add(new JLabel("Δεν υπάρχουν δεδομένα για αυτό το έτος", JLabel.CENTER));
                        }
                        else{
                            Locale greekLocale = Locale.forLanguageTag("el-GR");
                            for (Map.Entry<YearMonth, List<WeatherRecord>> entry : recordsByMonth.entrySet()) {
                                String monthName = entry.getKey().getMonth()
                                        .getDisplayName(TextStyle.FULL_STANDALONE, greekLocale);

                                JPanel monthPanel = new JPanel(new GridLayout(3, 2, 5, 5));
                                monthPanel.setBorder(BorderFactory.createTitledBorder(monthName));

                                monthPanel.add(new JLabel("Μέση μέγιστη ημερήσια θερμοκρασία:"));
                                monthPanel.add(new JLabel(getOptionalText(analyticsService.calculateMeanMaxTemp(entry.getValue()), "°C")));

                                monthPanel.add(new JLabel("Συνολικό μηνιαίο ύψος υετού:"));
                                monthPanel.add(new JLabel(getOptionalText(analyticsService.calculatePrecipitationSum(entry.getValue()), "mm")));

                                monthPanel.add(new JLabel("Πλήθος ημερών με μέγιστη θερμοκρασία τουλάχιστον 30°C:"));
                                monthPanel.add(new JLabel(String.format("%d", analyticsService.calculateNumOfHotDays(entry.getValue()))));

                                resultsPanel.add(monthPanel);
                            }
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
        resultsArea.add(incompleteFieldsLabel, BorderLayout.NORTH);
        resultsArea.add(resultsWrapper, BorderLayout.CENTER);

        JScrollPane scrollPane = new JScrollPane(resultsArea);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null); // Προαιρετικό: αφαιρεί το διπλό περίγραμμα

        centerWrapper.add(scrollPane, BorderLayout.CENTER);
        panel.add(centerWrapper, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private Integer[] getAllYearsUntil1980(){
        int currentYear = LocalDate.now().getYear();
        Integer[] years = new Integer[currentYear - 1979];
        for (int i=0;i<=currentYear-1980;i++){
            years[i] = 2026-i;
        }
        return years;
    }

    private void setCurrentState(WindowState state) {
        if (state == WindowState.SHOW_AVAILABLE_CITIES && !refreshAvailableCities()) {
            return;
        }
        if (state == WindowState.HOME) {
            resetBasicStats();
            resetMonthlyStats();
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
        monthlyYearComboBox.setSelectedIndex(-1);
        monthlyResultsPanel.removeAll();
        monthlyResultsPanel.setVisible(false);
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