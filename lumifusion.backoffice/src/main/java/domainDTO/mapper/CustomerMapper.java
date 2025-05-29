package domainDTO.mapper;

import domain.costumer.Customer;
import domain.representative.Representative;
import domainDTO.CustomerDTO;
import domainDTO.RepresentativeDTO;

import java.util.List;
import java.util.stream.Collectors;

public abstract class CustomerMapper {

    /**
     * Maps a Customer entity to a CustomerDTO
     *
     * @param customer The Customer entity to map
     * @return The corresponding CustomerDTO
     */
    public static CustomerDTO toDTO(Customer customer) {
        if (customer == null) {
            return null;
        }

        List<RepresentativeDTO> representativeDTOs = customer.getRepresentatives().stream()
                .map(CustomerMapper::toRepresentativeDTO)
                .collect(Collectors.toList());

        return new CustomerDTO(
                customer.getInternID(),
                customer.getType().toString(),
                customer.getStatus().toString(),
                customer.getVatNumber().getVat(),
                customer.getAddress().getStreet().getStreet(),
                customer.getAddress().getCity().getCity(),
                customer.getAddress().getCountry().toString(),
                customer.getAddress().getZipCode().getZip(),
                customer.getPhoneNumber().toString(),
                customer.getName().getFirstName(),
                customer.getName().getLastName(),
                representativeDTOs
        );
    }

    /**
     * Maps a list of Customer entities to a list of CustomerDTOs
     *
     * @param customers The list of Customer entities to map
     * @return The corresponding list of CustomerDTOs
     */
    public static List<CustomerDTO> toDTOList(List<Customer> customers) {
        return customers.stream()
                .map(CustomerMapper::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Maps a Representative entity to a RepresentativeDTO
     *
     * @param representative The Representative entity to map
     * @return The corresponding RepresentativeDTO
     */
    private static RepresentativeDTO toRepresentativeDTO(Representative representative) {
        if (representative == null) {
            return null;
        }

        // Note: This implementation assumes Representative has these methods
        // Adjust according to your actual Representative class implementation
        return new RepresentativeDTO(
                representative.getInternID(),
                representative.getName().getFirstName(),
                representative.getName().getLastName(),
                representative.getPosition().toString(),
                representative.getEmail().toString(),
                representative.getPhoneNumber().toString(),
                representative.isActive().toString()
        );
    }
}
