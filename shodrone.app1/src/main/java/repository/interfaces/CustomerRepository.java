package repository.interfaces;

import domain.costumer.Customer;
import domain.representative.Representative;

/**
 * Repository interface for Customer-specific queries.
 */
public interface CustomerRepository {
    /**
     * Gets a representative by customer and representative ID.
     *
     * @param cId customer ID
     * @param rId representative ID
     * @return the Representative or null if not found
     */
    Representative getRepresentativeById(Long cId, Long rId);

    /**
     * Finds a customer by VAT number.
     *
     * @param vatNumber the VAT number
     * @return the Customer or null if not found
     */
    Customer findByVatNumber(String vatNumber);

    /**
     * Same as save() method but to update customer.
     *
     * @param c the customer to update
     */
    void update(Customer c);
}
