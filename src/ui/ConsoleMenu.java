package ui;

import Utils.TimePeriodUtil;
import api.WeatherApiClient;
import model.City;
import repository.CityRepository;
import repository.JdbcCityRepository;
import repository.JdbcWeatherRepository;
import repository.WeatherRepository;
import service.WeatherService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class ConsoleMenu extends JFrame {

    private  final CityRepository cityRepository = new JdbcCityRepository();
    private final WeatherRepository weatherRepository = new JdbcWeatherRepository();
    private final WeatherService weatherService = new WeatherService(cityRepository,weatherRepository);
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

    public ConsoleMenu() {
        setTitle("MeteoAnalytics");
        ImageIcon icon = new ImageIcon("icon.png");
        setIconImage(icon.getImage());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Register each screen with its enum name
        mainContainer.add(createHomePanel(), WindowState.HOME.name());
        mainContainer.add(createInsertFromApiPanel(), WindowState.INSERT_FROM_API.name());

        add(mainContainer);
        setCurrentState(WindowState.HOME);

        setSize(450, 300);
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

    private void setCurrentState(WindowState state) {
        cardLayout.show(mainContainer, state.name());
    }

    private JButton createButton(String text, ActionListener actionListener) {
        JButton button = new JButton(text);
        button.addActionListener(actionListener);
        return button;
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
            }
            client.fetchAndSaveWeather(city, startDate, endDate);
            JOptionPane.showMessageDialog(this,"Τα δεδομένα προστέθηκαν με επιτυχία","Επιτυχία",JOptionPane.INFORMATION_MESSAGE);
        }
        catch (Exception e){
            JOptionPane.showMessageDialog(this,e.getMessage(),"Σφάλμα",JOptionPane.ERROR_MESSAGE);
        }

    }
}