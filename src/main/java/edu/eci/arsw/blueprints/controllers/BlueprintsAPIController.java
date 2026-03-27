package edu.eci.arsw.blueprints.controllers;

import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import edu.eci.arsw.blueprints.persistence.BlueprintNotFoundException;
import edu.eci.arsw.blueprints.persistence.BlueprintPersistenceException;
import edu.eci.arsw.blueprints.services.BlueprintsServices;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/blueprints")
public class BlueprintsAPIController {

    private final BlueprintsServices services;

    public BlueprintsAPIController(BlueprintsServices services) { this.services = services; }

    // GET /blueprints
    @GetMapping
    @Operation(summary = "Devolver los blueprints que existen",
        description = "Endpoint que devuelve un conjunto de blueprints al usuario"
    )
    @ApiResponses (value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200",
            description = "Devuelve todos los blueprints de manera exitosa"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
            description = "Blueprints no encontrados"
        )
    })
    public ResponseEntity<Set<Blueprint>> getAll() {
        return ResponseEntity.ok(services.getAllBlueprints());
    }

    // GET /blueprints/{author}
    @GetMapping("/{author}")
    @Operation(summary = "Devolver los blueprints que existen por AUTOR",
        description = "Endpoint que devuelve un conjunto de blueprints por AUTOR al usuario"
    )
    @ApiResponses (value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
            description = "Obtener los blueprints por AUTOR exitoso"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
            description = "Solicitud no encontrada, no existe el autor")
    })
    public ResponseEntity<?> byAuthor(@PathVariable String author) {
        try {
            return ResponseEntity.ok(services.getBlueprintsByAuthor(author));
        } catch (BlueprintNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("No encontrado 404", e.getMessage()));
        }
    }

    // GET /blueprints/{author}/{bpname}
    @GetMapping("/{author}/{bpname}")
    @Operation(summary = "Devolver los blueprints que existen por AUTOR y nombre del BLUEPRINT",
        description = "Endpoint que devuelve un conjunto de blueprints por AUTOR y nombre del BLUEPRINT al usuario"
    )
    @ApiResponses (value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
            description = "Obtener los blueprints exitoso"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
            description = "Solicitud no encontrada, no existe el autor o el blueprint o ambos")
    })
    public ResponseEntity<?> byAuthorAndName(@PathVariable String author, @PathVariable String bpname) {
        try {
            return ResponseEntity.ok(services.getBlueprint(author, bpname));
        } catch (BlueprintNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("No encontrado 404", e.getMessage()));
        }
    }

    // POST /blueprints
    @Operation(summary = "Crear un nuevo BLUEPRINT",
        description = "Endopoint que devuelve si fue exitoso o no la creación de ese BLUEPRINT"
    )
    @ApiResponses (value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
            description = "Creación del blueprint exitoso"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403",
            description = "Solicitud no corresponde revisa los datos ingresados")
    })
    @PostMapping
    public ResponseEntity<?> add(@Valid @RequestBody NewBlueprintRequest req) {
        try {
            Blueprint bp = new Blueprint(req.author(), req.name(), req.points());
            services.addNewBlueprint(bp);
            return ResponseEntity.status(HttpStatus.CREATED).build();
        } catch (BlueprintPersistenceException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("No encontrado 404", e.getMessage()));
        }
    }

    // PUT /blueprints/{author}/{bpname}/points
    @Operation(summary = "Actualizar los puntos de un blueprint y según su autor",
        description = "Endopoint que devuelve si fue exitoso o no la actualización de ese BLUEPRINT"
    )
    @ApiResponses (value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "202",
            description = "Blueprint actualizado correctamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
            description = "Blueprint por autor no encontrado, no fue posible modificarlo")
    })
    @PutMapping("/{author}/{bpname}/points")
    public ResponseEntity<?> addPoint(@PathVariable String author, @PathVariable String bpname,
                                      @RequestBody Point p) {
        try {
            services.addPoint(author, bpname, p.x(), p.y());
            return ResponseEntity.status(HttpStatus.ACCEPTED).build();
        } catch (BlueprintNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("No encontrado 404", e.getMessage()));
        }
    }

    public record ApiResponse<T>(int code, String message, T data){}


    public record NewBlueprintRequest(
            @NotBlank String author,
            @NotBlank String name,
            @Valid java.util.List<Point> points
    ) { }
}

