package cz.qplay.api.changelog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/** Mapování na tabulku {@code changelog_entries} (viz db/schema.sql), sekce "Changelog". */
@Entity
@Table(name = "changelog_entries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChangelogEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Column(name = "body", nullable = false)
    private String body;

    @Column(name = "tag", nullable = false, length = 24)
    private String tag;

    @Column(name = "published_by", nullable = false, length = 36)
    private String publishedBy;

    @Column(name = "published_at", nullable = false)
    private Instant publishedAt;
}
