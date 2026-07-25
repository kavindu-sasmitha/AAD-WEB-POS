package lk.ijse.spring_boot_practice_pos;

import lk.ijse.spring_boot_practice_pos.Dto.ItemDto;
import lk.ijse.spring_boot_practice_pos.entity.ItemEntity;
import org.modelmapper.ModelMapper;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();

        modelMapper.typeMap(ItemDto.class, ItemEntity.class)
                .addMapping(ItemDto::getItemQuantity, ItemEntity::setItemQty);
        modelMapper.typeMap(ItemEntity.class, ItemDto.class)
                .addMapping(ItemEntity::getItemQty, ItemDto::setItemQuantity);

        return modelMapper;
    }
}