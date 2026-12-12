package com.progtech.backend.adapter.output.memory;

import com.progtech.backend.core.domain.CourierHub;
import com.progtech.backend.core.port.output.CourierHubPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class CourierHubInMemoryAdapter implements CourierHubPort {

    private static final List<CourierHub> HUBS = List.of(
        new CourierHub("albazine", "Albazine (Parque de Albazine)", -25.8372013, 32.6379206),
        new CourierHub("juventude", "Praça da Juventude (Moza Banco)", -25.8832981, 32.6054484),
        new CourierHub("zimpeto", "Zimpeto Square", -25.8767888, 32.5655826),
        new CourierHub("benfica", "Benfica (Farmácia Benfica)", -25.8884071, 32.5651071),
        new CourierHub("xikeleni", "Xikeleni (Farmácia do Xiquelene)", -25.9255159, 32.6081448),
        new CourierHub("costa_do_sol", "Costa do Sol (Praia)", -25.9225000, 32.6400000),
        new CourierHub("museu", "Museu", -25.9761900, 32.5874150),
        new CourierHub("guerra_popular", "Av. Guerra Popular (Laurentina)", -25.9695160, 32.5669150),
        new CourierHub("shoprite_maputo", "Shoprite de Maputo", -25.9527389, 32.5793917),
        new CourierHub("junta", "Junta", -25.9349970, 32.5505054),
        new CourierHub("brigada_montada", "Brigada Montada", -25.9437090, 32.5403440),
        new CourierHub("casa_branca", "Casa Branca (N4)", -25.9332980, 32.5033730),
        new CourierHub("shoprite_matola", "Shoprite Matola", -25.9517700, 32.4608100),
        new CourierHub("malhampsene", "Malhampsene", -25.8875630, 32.4334530),
        new CourierHub("matola_gare", "Matola Gare", -25.8290391, 32.4510873),
        new CourierHub("primeira_rotunda", "Primeira Rotunda da Circular", -25.8109226, 32.5464677),
        new CourierHub("agostinho_neto", "Agostinho Neto", -25.7739680, 32.6077890),
        new CourierHub("t3", "T3 Supermarket", -25.8937947, 32.5381433),
        new CourierHub("marracuene", "Marracuene", -25.7394, 32.6744)
    );

    @Override
    public List<CourierHub> findAll() {
        return HUBS;
    }

    @Override
    public Optional<CourierHub> findById(String id) {
        return HUBS.stream().filter(h -> h.getId().equals(id)).findFirst();
    }
}
