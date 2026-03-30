package com.warehouse.hub.config;

import com.warehouse.hub.model.Robot;
import com.warehouse.hub.model.Stock;
import com.warehouse.hub.model.TaskStatus;
import com.warehouse.hub.model.WarehouseTask;
import com.warehouse.hub.repository.RobotRepository;
import com.warehouse.hub.repository.StockRepository;
import com.warehouse.hub.repository.WarehouseTaskRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoDataLoader {

    @Bean
    CommandLineRunner seedData(StockRepository stockRepository,
                               WarehouseTaskRepository warehouseTaskRepository,
                               RobotRepository robotRepository) {
        return args -> {
            if (stockRepository.count() == 0) {
                Stock stockA = new Stock();
                stockA.setMaterialId("MAT-1000");
                stockA.setQuantity(12);
                stockA.setThreshold(20);
                stockRepository.save(stockA);

                Stock stockB = new Stock();
                stockB.setMaterialId("MAT-2000");
                stockB.setQuantity(45);
                stockB.setThreshold(15);
                stockRepository.save(stockB);
            }

            if (warehouseTaskRepository.count() == 0) {
                WarehouseTask task = new WarehouseTask();
                task.setBinLocation("BIN-A1-01");
                task.setStatus(TaskStatus.PENDING);
                warehouseTaskRepository.save(task);
            }

            if (robotRepository.count() == 0) {
                Robot robot = new Robot();
                robot.setRobotId("RB-01");
                robot.setCurrentTask(1L);
                robot.setIsBlocked(false);
                robotRepository.save(robot);
            }
        };
    }
}
