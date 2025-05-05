package controller;

import domain.costumer.Customer;
import domain.costumer.StatusCostumer;
import domain.showRequest.*;
import domain.valueObjects.Duration;
import domain.valueObjects.Geolocation;
import domain.valueObjects.NumberOfDrones;
import domain.valueObjects.RequestDescription;
import repository.CustomerRepository;
import repository.ShowRequestRepository;
import utils.NotificationService;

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
            Schedule schedule
    ) {
        try {
            Customer customer = customerRepository.findById(customerId);
            if (customer == null) {
                NotificationService.error("Customer not found.");
                return;
            }

            if (customer.getStatus() == StatusCostumer.DELETED || customer.getStatus() == StatusCostumer.INFRINGEMENT) {
                NotificationService.error("Cannot create show request for a deleted or infrigement customer.");
                return;
            }

            NumberOfDrones drones = new NumberOfDrones(numberOfDrones);
            Duration duration = new Duration(durationMinutes);
            RequestDescription description = new RequestDescription(descriptionText);
            Geolocation location = new Geolocation(latitude, longitude);

            ShowRequest request = new ShowRequest(customer, drones, duration, schedule, location, description);
            showRequestRepository.save(request);
            NotificationService.info("Show request successfully registered.");

        } catch (Exception e) {
            NotificationService.error("Failed to register show request: " + e.getMessage());
        }
    }
}
