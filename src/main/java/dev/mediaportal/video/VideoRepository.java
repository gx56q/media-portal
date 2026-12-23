package dev.mediaportal.video;

import org.springframework.data.jpa.repository.JpaRepository;

interface VideoRepository extends JpaRepository<Video, Long> {
}
