package controller;

import domain.costumer.Customer;
import domain.costumer.StatusCostumer;
import domain.showRequest.Schedule;
import domain.showRequest.ShowRequest;
import domain.valueObjects.Description;
import domain.valueObjects.Duration;
import domain.valueObjects.Geolocation;
import domain.valueObjects.NumberOfDrones;
import repository.CustomerRepository;
import repository.ShowRequestRepository;
import utils.NotificationService;

import java.io.File;
import java.util.List;

public class ShowRequestController {

    private final CustomerRepository customerRepository;
    private final ShowRequestRepository showRequestRepository;

    public ShowRequestController(CustomerRepository customerRepository, ShowRequestRepository showRequestRepository) {
        this.customerRepository = customerRepository;
        this.showRequestRepository = showRequestRepository;
    }

    public void registerShowRequest(
            long customerId,
            int numberOfDrones,
            int durationMinutes,
            String descriptionText,
            double latitude,
            double longitude,
            Schedule schedule,
            File figuresFile,
            boolean requestNewFigure,
            String exclusivityRequirements
    ) {
        try {
            Customer customer = customerRepository.findById(customerId);
            if (customer == null) {
                NotificationService.warning("Customer does not exist.");
                return;
            }

            if (customer.getStatus() == StatusCostumer.DELETED || customer.getStatus() == StatusCostumer.INFRINGEMENT) {
                NotificationService.error("Cannot create show request for a deleted or infringement customer.");
                return;
            }

            NumberOfDrones drones = new NumberOfDrones(numberOfDrones);
            Duration duration = new Duration(durationMinutes);
            Description description = new Description(descriptionText);
            Geolocation location = new Geolocation(latitude, longitude);

            List<String> figureSequence = handleFiguresFile(figuresFile);

            String exclusivity = handleExclusivity(requestNewFigure, exclusivityRequirements);

            ShowRequest request = new ShowRequest(customer, drones, duration, schedule, location, description, figureSequence, exclusivity);

            request.setStatus("pending");

            showRequestRepository.save(request);

            NotificationService.info("Show request successfully registered with status 'pending'.");
            NotificationService.info("Figures requested: " + String.join(", ", request.getFigureSequence()));
            NotificationService.info("Exclusivity requirements: " + request.getExclusivity());

        } catch (Exception e) {
            NotificationService.error("Failed to register show request: " + e.getMessage());
        }
    }


    private List<String> handleFiguresFile(File figuresFile) {
        // Logic to read the .txt file and extract the sequence of figures
        // For now, this will return an empty list as a placeholder
        return List.of(); // Implement reading logic for figures here
    }

    private String handleExclusivity(boolean requestNewFigure, String exclusivityRequirements) {
        if (requestNewFigure && exclusivityRequirements != null && !exclusivityRequirements.isBlank()) {
            return exclusivityRequirements;
        }
        return "No exclusivity requested"; // Default if no exclusivity is requested
    }
}
