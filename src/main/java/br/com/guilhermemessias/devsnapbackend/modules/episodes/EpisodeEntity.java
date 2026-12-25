package br.com.guilhermemessias.devsnapbackend.modules.episodes;

import br.com.guilhermemessias.devsnapbackend.modules.episodes.enums.StatusEpisode;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "episodes")
@NoArgsConstructor
@Data
public class EpisodeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    private StatusEpisode status;
}
