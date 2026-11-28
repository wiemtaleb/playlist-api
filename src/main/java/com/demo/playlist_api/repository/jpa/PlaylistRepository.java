package com.demo.playlist_api.repository.jpa;

import com.demo.playlist_api.models.records.PlaylistSummary;
import com.demo.playlist_api.repository.entities.PlaylistEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PlaylistRepository extends JpaRepository<PlaylistEntity, Long> {
    @EntityGraph(attributePaths = {"items", "items.song"})
    Optional<PlaylistEntity> findWithItemsById(Long id);

    @Query("""
        select new com.demo.playlist_api.models.records.PlaylistSummary(
            p.id, p.name, p.description, count(i))
        from PlaylistEntity p left join p.items i
        group by p.id, p.name, p.description
        order by p.id
        """)
    List<PlaylistSummary> findAllSummaries();
}
