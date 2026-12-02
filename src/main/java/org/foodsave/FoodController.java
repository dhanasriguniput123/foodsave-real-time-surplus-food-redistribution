package org.foodsave;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api")
public class FoodController {
    public record Donation(long id, String name, String category, int quantity, String unit, String donor,
                           String location, LocalDateTime expiresAt, String status) {}
    public record DonationRequest(@NotBlank String name, @NotBlank String category, @Min(1) int quantity,
                                  @NotBlank String unit, @NotBlank String donor, @NotBlank String location,
                                  @Future LocalDateTime expiresAt) {}
    private final AtomicLong ids = new AtomicLong(8);
    private final List<Donation> donations = new CopyOnWriteArrayList<>(List.of(
        item(1,"Farmers market produce box","Produce",18,"boxes","Green Valley Farm","Brooklyn, NY",5),
        item(2,"Fresh sourdough loaves","Bakery",12,"loaves","Sunday Bread Co.","Williamsburg, NY",8),
        item(3,"Seasonal vegetable mix","Produce",24,"lbs","Harvest Table","Brooklyn, NY",11),
        item(4,"Prepared lunch bowls","Prepared meals",10,"meals","Good Day Kitchen","Downtown Brooklyn",3),
        item(5,"Dairy & yogurt bundle","Dairy",15,"packs","Corner Market","Fort Greene, NY",16),
        item(6,"Mixed citrus crate","Produce",8,"crates","Sunrise Grocers","Brooklyn Heights, NY",23),
        item(7,"Pastry assortment","Bakery",20,"items","Little Oven","Park Slope, NY",6),
        item(8,"Pantry starter bags","Pantry",14,"bags","Community Co-op","Bed-Stuy, NY",31)
    ));
    private static Donation item(long id, String name, String cat, int qty, String unit, String donor, String loc, int hours) {
        return new Donation(id,name,cat,qty,unit,donor,loc,LocalDateTime.now().plusHours(hours),"Available");
    }
    @GetMapping("/donations")
    public List<Donation> list(@RequestParam(required=false) String category, @RequestParam(required=false) String q) {
        return donations.stream().filter(d -> d.status().equals("Available") && d.expiresAt().isAfter(LocalDateTime.now()))
            .filter(d -> category == null || category.equalsIgnoreCase("All items") || d.category().equalsIgnoreCase(category))
            .filter(d -> q == null || (d.name()+d.donor()+d.location()).toLowerCase().contains(q.toLowerCase()))
            .sorted(Comparator.comparing(Donation::expiresAt)).toList();
    }
    @PostMapping("/donations")
    @ResponseStatus(HttpStatus.CREATED)
    public Donation create(@Valid @RequestBody DonationRequest request) {
        Donation donation = new Donation(ids.incrementAndGet(), request.name(), request.category(), request.quantity(), request.unit(), request.donor(), request.location(), request.expiresAt(), "Available");
        donations.add(donation); return donation;
    }
    @PostMapping("/donations/{id}/claim")
    public Donation claim(@PathVariable long id) {
        for (int i=0;i<donations.size();i++) {
            Donation d=donations.get(i);
            if (d.id()==id && d.status().equals("Available") && d.expiresAt().isAfter(LocalDateTime.now())) {
                Donation claimed = new Donation(d.id(),d.name(),d.category(),d.quantity(),d.unit(),d.donor(),d.location(),d.expiresAt(),"Claimed");
                donations.set(i,claimed); return claimed;
            }
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT,"This listing is no longer available.");
    }
    @GetMapping("/stats")
    public Map<String,Object> stats() {
        int available= (int) donations.stream().filter(d->d.status().equals("Available")).count();
        return Map.of("available",available,"rescued",1284,"partners",42,"meals",518,"impact", "This week");
    }
}
