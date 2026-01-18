package software.ulpgc.project.application;

import software.ulpgc.project.architecture.io.Recorder;
import software.ulpgc.project.architecture.model.Movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DataBaseRecorder implements Recorder {
    private final Connection  connection;
    private final PreparedStatement statement;
    private int numberOfMovies;

    public DataBaseRecorder(Connection connection) throws SQLException {
        this.connection = connection;
        this.createTableIfNotExits();
        this.numberOfMovies = 0;
        this.statement = connection.prepareStatement("INSERT INTO movies (tconst,titleType,primaryTitle,originalTitle,isAdult,startYear,endYear,runtimeMinutes,genres) VALUES (?,?,?,?,?,?,?,?,?)");
    }

    private void createTableIfNotExits() throws SQLException {
        this.connection.createStatement().execute("CREATE TABLE IF NOT EXISTS movies (tconst STRING," +
                " titleType STRING," +
                " primaryTitle STRING," +
                " originalTitle STRING, " +
                " isAdult INTEGER, " +
                " startYear INTEGER, " +
                " endYear INTEGER, " +
                "runtimeMinutes INTEGER," +
                "genres STRING)");
    }

    @Override
    public void record(Stream<Movie> movies) {

        try {
            movies.forEach(this::record);
            flush();
            this.connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void record(Movie movie) {
        try {
            write(movie);
            isFlushNeed();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void isFlushNeed() throws SQLException {
        if (flushneed()) flush();
    }

    private void flush() throws SQLException {
        this.statement.executeBatch();
    }

    private boolean flushneed() {
        return ++numberOfMovies % 10000 ==0;
    }

    private void write(Movie movie) throws SQLException {
        this.statement.setString(1,movie.tconst());
        this.statement.setString(2,movie.titleType());
        this.statement.setString(3,movie.primaryTitle());
        this.statement.setString(4,movie.originalTitle());
        this.statement.setInt(5,BooleanToString(movie.isAdult()));
        this.statement.setInt(6,movie.startYear());
        this.statement.setInt(7,movie.endYear());
        this.statement.setInt(8,movie.runtimeMinutes());
        this.statement.setString(9,ArrayToString(movie.genres()));
        this.statement.addBatch();
    }

    private String ArrayToString(String[] genres) {
        return Arrays.stream(genres).collect(Collectors.joining(","));
    }

    private int BooleanToString(boolean adult) {
        return adult?1:0;
    }
}
