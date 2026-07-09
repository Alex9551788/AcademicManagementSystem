package com.wan.ems.web;

import com.wan.ems.entity.EntityDefinition;
import com.wan.ems.entity.EntityRegistry;
import com.wan.ems.service.EntityService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/entities")
public class EntityController {
    private final EntityRegistry registry;
    private final EntityService entityService;

    public EntityController(EntityRegistry registry, EntityService entityService) {
        this.registry = registry;
        this.entityService = entityService;
    }

    @GetMapping
    public Collection<EntityDefinition> definitions() {
        return registry.all();
    }

    @GetMapping("/{entity}")
    public List<Map<String, Object>> list(@PathVariable String entity,
                                          @RequestParam(defaultValue = "") String keyword) {
        return entityService.list(entity, keyword);
    }

    @PostMapping("/{entity}")
    public Map<String, Object> create(@PathVariable String entity,
                                      @RequestBody Map<String, Object> payload,
                                      HttpSession session) {
        return entityService.create(entity, payload, current(session));
    }

    @PutMapping("/{entity}/{id}")
    public Map<String, Object> update(@PathVariable String entity, @PathVariable long id,
                                      @RequestBody Map<String, Object> payload,
                                      HttpSession session) {
        return entityService.update(entity, id, payload, current(session));
    }

    @DeleteMapping("/{entity}/{id}")
    public Map<String, Object> delete(@PathVariable String entity, @PathVariable long id,
                                      HttpSession session) {
        return entityService.delete(entity, id, current(session));
    }

    private static LoggedInUser current(HttpSession session) {
        return (LoggedInUser) session.getAttribute(AuthInterceptor.SESSION_USER);
    }
}
