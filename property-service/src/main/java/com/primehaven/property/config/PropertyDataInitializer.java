package com.primehaven.property.config;

import com.primehaven.property.model.ListingType;
import com.primehaven.property.model.Property;
import com.primehaven.property.model.PropertyStatus;
import com.primehaven.property.model.PropertyType;
import com.primehaven.property.repository.PropertyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class PropertyDataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(PropertyDataInitializer.class);

    @Bean
    public CommandLineRunner initProperties(PropertyRepository propertyRepository) {
        return args -> {
            if (propertyRepository.count() == 0) {
                logger.info("Property database empty. Seeding PrimeHaven signature properties...");

                // 1. Luxury Villa
                Property villa = new Property();
                villa.setTitle("The Grand Azure Waterfront Villa");
                villa.setDescription("Exquisite modern 5-bedroom luxury estate featuring private infinity pool, panoramic ocean views, smart-home automation, and private boat dock.");
                villa.setPropertyType(PropertyType.VILLA);
                villa.setListingType(ListingType.FOR_SALE);
                villa.setPrice(new BigDecimal("2850000.00"));
                villa.setBedrooms(5);
                villa.setBathrooms(6);
                villa.setAreaSqFt(6500.0);
                villa.setAddress("742 Ocean Drive");
                villa.setCity("Miami");
                villa.setState("FL");
                villa.setZipCode("33139");
                villa.setStatus(PropertyStatus.AVAILABLE);
                villa.setAgentId(2L);
                villa.setAgentName("Sarah Jenkins");
                villa.setAgentEmail("sarah.jenkins@primehaven.com");
                propertyRepository.save(villa);

                // 2. High-rise Penthouse
                Property penthouse = new Property();
                penthouse.setTitle("Skyline Prestige Penthouse");
                penthouse.setDescription("Breathtaking 360-degree city view penthouse with floor-to-ceiling glass, custom Italian marble kitchen, and private rooftop terrace.");
                penthouse.setPropertyType(PropertyType.PENTHOUSE);
                penthouse.setListingType(ListingType.FOR_SALE);
                penthouse.setPrice(new BigDecimal("1950000.00"));
                penthouse.setBedrooms(3);
                penthouse.setBathrooms(4);
                penthouse.setAreaSqFt(3800.0);
                penthouse.setAddress("100 Financial District Plaza, Suite 48");
                penthouse.setCity("New York");
                penthouse.setState("NY");
                penthouse.setZipCode("10005");
                penthouse.setStatus(PropertyStatus.AVAILABLE);
                penthouse.setAgentId(2L);
                penthouse.setAgentName("Sarah Jenkins");
                penthouse.setAgentEmail("sarah.jenkins@primehaven.com");
                propertyRepository.save(penthouse);

                // 3. Commercial Office Building
                Property commercial = new Property();
                commercial.setTitle("Apex Tech Center Commercial Suites");
                commercial.setDescription("Class-A commercial building designed for technology enterprises, LEED Gold certified, with multi-tenant conference facilities and high-speed fiber.");
                commercial.setPropertyType(PropertyType.COMMERCIAL);
                commercial.setListingType(ListingType.FOR_RENT);
                commercial.setPrice(new BigDecimal("18500.00")); // Monthly rent
                commercial.setBedrooms(0);
                commercial.setBathrooms(8);
                commercial.setAreaSqFt(12500.0);
                commercial.setAddress("500 Innovation Way");
                commercial.setCity("Austin");
                commercial.setState("TX");
                commercial.setZipCode("78701");
                commercial.setStatus(PropertyStatus.AVAILABLE);
                commercial.setAgentId(2L);
                commercial.setAgentName("Sarah Jenkins");
                commercial.setAgentEmail("sarah.jenkins@primehaven.com");
                propertyRepository.save(commercial);

                logger.info("PrimeHaven signature properties successfully seeded.");
            }
        };
    }
}
