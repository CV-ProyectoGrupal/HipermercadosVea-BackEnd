package com.plaza_vea.plaza.vea.pedido.controlador;

import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.plaza_vea.plaza.vea.cliente.entidad.Cliente;
import com.plaza_vea.plaza.vea.pedido.dto.AdminDashboardDto;
import com.plaza_vea.plaza.vea.pedido.dto.CambioEstadoPedidoDto;
import com.plaza_vea.plaza.vea.pedido.dto.PedidoDetalleDto;
import com.plaza_vea.plaza.vea.pedido.dto.PedidoResumenDto;
import com.plaza_vea.plaza.vea.pedido.servicio.PedidoService;
import com.plaza_vea.plaza.vea.transversal.paginacion.PageResponse;
import com.plaza_vea.plaza.vea.transversal.paginacion.Paginacion;
import com.plaza_vea.plaza.vea.transversal.seguridad.AdminAccess;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/** Endpoints operativos de administración de pedidos. */
@RestController
@RequestMapping("/api/admin")
@Tag(name = "9. Admin", description = "Operación administrativa: monitoreo y gestión de pedidos.")
@SecurityRequirement(name = "bearerSupabase")
public class AdminPedidoController {

    private final PedidoService pedidoService;
    private final AdminAccess adminAccess;

    public AdminPedidoController(PedidoService pedidoService, AdminAccess adminAccess) {
        this.pedidoService = pedidoService;
        this.adminAccess = adminAccess;
    }

    @GetMapping("/dashboard/resumen")
    @Operation(summary = "Resumen operativo", description = "KPIs de pedidos para el panel admin.")
    public AdminDashboardDto resumen() {
        adminAccess.exigirAdmin();
        return pedidoService.resumenDashboard();
    }

    @GetMapping("/pedidos")
    @Operation(summary = "Listar pedidos (admin)", description = "Lista todos los pedidos con filtro opcional por estado.")
    public PageResponse<PedidoResumenDto> listar(
            @RequestParam(required = false) String estado,
            Pageable pageable) {
        adminAccess.exigirAdmin();
        return Paginacion.de(
                pedidoService.listarTodos(estado, Paginacion.pageable(pageable.getPageNumber(), pageable.getPageSize())),
                r -> r);
    }

    @GetMapping("/pedidos/{numero}")
    @Operation(summary = "Detalle de pedido (admin)")
    public PedidoDetalleDto detalle(@PathVariable String numero) {
        adminAccess.exigirAdmin();
        return pedidoService.detalleAdmin(numero);
    }

    @PatchMapping("/pedidos/{numero}/estado")
    @Operation(summary = "Cambiar estado de pedido",
            description = "Aplica transición de estado validada y registra historial.")
    public PedidoDetalleDto cambiarEstado(@PathVariable String numero,
                                          @Valid @RequestBody CambioEstadoPedidoDto dto) {
        Cliente admin = adminAccess.exigirAdmin();
        return pedidoService.cambiarEstado(numero, dto.estado(), dto.comentario(), admin.getId());
    }
}
