package software.ulpgc.project.architecture.io;

import software.ulpgc.project.architecture.model.Movie;

import java.util.stream.Stream;

public interface Recorder {
    void record(Stream<Movie> movies);
}
