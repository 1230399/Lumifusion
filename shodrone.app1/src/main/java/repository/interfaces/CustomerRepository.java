package repository.interfaces;

import domain.costumer.Customer;
import domain.representative.Representative;

public interface CustomerRepository {
    Representative getRepresentativeById(Long cId, Long rId);

    Customer findByVatNumber(String vatNumber);
}
