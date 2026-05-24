package rikkei.edu.ex01.Aspect;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import rikkei.edu.ex01.model.dto.StockRequest;
import rikkei.edu.ex01.model.entity.InventoryLog;
import rikkei.edu.ex01.repository.InventoryLogRepository;

import java.time.LocalDateTime;

@Aspect
@Component
@RequiredArgsConstructor
public class InventoryAspect {

    private final InventoryLogRepository inventoryLogRepository;

    @Before("""
            execution(* rikkei.edu.ex01.service.ProductService.deleteProduct(..))
            && args(id, username, role)
            """)
    public void checkAdminBeforeDelete(Long id, String username, String role) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new SecurityException("Bạn không có quyền xoá sản phẩm. Chỉ ADMIN được phép xoá.");
        }
    }

    @AfterReturning(
            pointcut = """
                    execution(* rikkei.edu.ex01.service.ProductService.stockIn(..))
                    && args(request, username, role)
                    """,
            returning = "result"
    )
    public void logAfterStockIn(JoinPoint joinPoint, StockRequest request, String username, String role, Object result) {
        String detail = String.format(
                "[%s] - User: [%s] performed [STOCK_IN] successfully. Quantity changed: [+%d]",
                LocalDateTime.now(),
                username,
                request.getQuantity()
        );

        InventoryLog log = InventoryLog.builder()
                .timestamp(LocalDateTime.now())
                .username(username)
                .action("STOCK_IN")
                .detail(detail)
                .build();

        inventoryLogRepository.save(log);
    }

    @AfterReturning(
            pointcut = """
                    execution(* rikkei.edu.ex01.service.ProductService.stockOut(..))
                    && args(request, username, role)
                    """,
            returning = "result"
    )
    public void logAfterStockOut(JoinPoint joinPoint, StockRequest request, String username, String role, Object result) {
        String detail = String.format(
                "[%s] - User: [%s] performed [STOCK_OUT] successfully. Quantity changed: [-%d]",
                LocalDateTime.now(),
                username,
                request.getQuantity()
        );

        InventoryLog log = InventoryLog.builder()
                .timestamp(LocalDateTime.now())
                .username(username)
                .action("STOCK_OUT")
                .detail(detail)
                .build();

        inventoryLogRepository.save(log);
    }

    @Around("""
            execution(* rikkei.edu.ex01.service.ProductService.inspectInventory(..))
            && args(username, role)
            """)
    public Object trackInspectInventoryTime(
            ProceedingJoinPoint joinPoint,
            String username,
            String role
    ) throws Throwable {

        long start = System.currentTimeMillis();

        Object result = joinPoint.proceed();

        long end = System.currentTimeMillis();

        System.out.println("inspectInventory executed in " + (end - start) + " ms");

        return result;
    }
}