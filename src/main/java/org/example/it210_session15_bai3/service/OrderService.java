package org.example.it210_session15_bai3.service;

import jakarta.persistence.criteria.Order;
import org.example.it210_session15_bai3.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    private static final List<String> ALLOWED_SORT_COLUMNS = Arrays.asList("createdAt", "totalAmount");

    public Page<Order> getOrderHistory(Long userId, String status, int page, int size, String sortBy, String sortDir) {

        int jpaPage = (page < 1) ? 0 : page - 1;

        if (!ALLOWED_SORT_COLUMNS.contains(sortBy)) {
            sortBy = "createdAt"; // Gán về mặc định nếu truyền mã độc hoặc cột linh tinh
        }

        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(jpaPage, size, sort);

        Page<Order> resultPage = executeQuery(userId, status, pageable);

        if (jpaPage > 0 && jpaPage >= resultPage.getTotalPages() && resultPage.getTotalPages() > 0) {
            int lastPage = resultPage.getTotalPages() - 1;
            pageable = PageRequest.of(lastPage, size, sort);
            resultPage = executeQuery(userId, status, pageable);
        }

        return resultPage;
    }

    private Page<Order> executeQuery(Long userId, String status, Pageable pageable) {
        if (status == null || status.equalsIgnoreCase("ALL")) {
            return orderRepository.findByUserId(userId, pageable);
        } else {
            return orderRepository.findByUserIdAndStatus(userId, status, pageable);
        }
    }
}