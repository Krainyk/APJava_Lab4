package mapper;

import domain.Car;
import domain.Client;
import domain.CorporateClient;
import domain.Job;
import domain.Mechanic;
import domain.RepairOrder;
import org.springframework.stereotype.Component;
import dto.CarRequest;
import dto.CarResponse;
import dto.ClientRequest;
import dto.ClientResponse;
import dto.JobRequest;
import dto.JobResponse;
import dto.MechanicRequest;
import dto.MechanicResponse;
import dto.OrderResponse;

import java.math.BigDecimal;
import java.util.List;

@Component
public class ApiMapper {
    public Client toDomain(ClientRequest request) {
        boolean corporate = request.companyName() != null
                || request.partsDiscountPercent() != null
                || request.laborDiscountPercent() != null;
        if (!corporate) {
            return new Client(request.name(), request.phone());
        }
        return new CorporateClient(request.name(), request.phone(), request.companyName(),
                zeroWhenAbsent(request.partsDiscountPercent()), zeroWhenAbsent(request.laborDiscountPercent()));
    }

    public ClientResponse toResponse(Client client) {
        String companyName = client instanceof CorporateClient corporateClient
                ? corporateClient.getCompanyName() : null;
        return new ClientResponse(client.getId(), client.getName(), client.getPhone(), companyName,
                client.getPartsDiscountPercent(), client.getLaborDiscountPercent());
    }

    public Car toDomain(CarRequest request, Client owner) {
        return new Car(request.vin(), request.brand(), request.model(), request.year(), owner);
    }

    public CarResponse toResponse(Car car) {
        return new CarResponse(car.getId(), car.getVinCode(), car.getBrand(), car.getModel(),
                car.getYear(), car.getOwner().getId());
    }

    public Mechanic toDomain(MechanicRequest request) {
        return new Mechanic(request.name(), request.specialization());
    }

    public MechanicResponse toResponse(Mechanic mechanic) {
        return new MechanicResponse(mechanic.getId(), mechanic.getName(), mechanic.getSpecialization());
    }

    public Job toDomain(JobRequest request) {
        return new Job(request.description(), request.partsPrice(), request.laborPrice());
    }

    public JobResponse toResponse(Job job) {
        return new JobResponse(job.getId(), job.getDescription(), job.getPartsPrice(),
                job.getJobPrice(), job.isCompleted());
    }

    public OrderResponse toResponse(RepairOrder order) {
        List<JobResponse> jobs = order.getJobs().stream().map(this::toResponse).toList();
        return new OrderResponse(order.getId(), order.getCar().getVinCode(), order.getStatus(),
                order.getMechanic() == null ? null : order.getMechanic().getId(), jobs,
                order.getFinalPrice(), order.getCompletedAt(), order.calculateBaseTotal());
    }

    private BigDecimal zeroWhenAbsent(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
