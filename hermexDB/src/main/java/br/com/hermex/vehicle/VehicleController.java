package br.com.hermex.vehicle;

import java.math.BigDecimal;
import java.util.List;
import br.com.hermex.common.NotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Catálogo público de veículos ativos usado pelo front-end. */
@RestController @RequestMapping("/api/v1/vehicles")
public class VehicleController {
    private final VehicleRepository repository;public VehicleController(VehicleRepository repository){this.repository=repository;}
    @GetMapping public List<VehicleResponse> list(){return repository.findAllByActiveTrueOrderByNameAsc().stream().map(VehicleResponse::from).toList();}
    @GetMapping("/{id}") public VehicleResponse get(@PathVariable String id){return repository.findByIdAndActiveTrue(id).map(VehicleResponse::from).orElseThrow(()->new NotFoundException("Veículo não encontrado."));}
    public record VehicleResponse(String id,String name,String subtitle,String category,int passengers,int luggage,String transmission,BigDecimal pricePerDay,String image){
        static VehicleResponse from(Vehicle v){return new VehicleResponse(v.getId(),v.getName(),v.getSubtitle(),v.getCategory(),v.getPassengers(),v.getLuggage(),v.getTransmission(),v.getPricePerDay(),v.getImage());}
    }
}
