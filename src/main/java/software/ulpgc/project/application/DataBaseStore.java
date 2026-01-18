package software.ulpgc.project.application;

import software.ulpgc.project.architecture.io.Store;
import software.ulpgc.project.architecture.model.Movie;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;
import java.util.stream.Stream;

public class DataBaseStore implements Store {
    private final Connection connection;

    public DataBaseStore(Connection connection) {
        this.connection = connection;
    }

    @Override
    public Stream<Movie> store() {
        try {
            ResultSet resultSet = connection.createStatement().executeQuery("SELECT * FROM movies");
            return StoreMoviesIn(resultSet);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Stream<Movie> StoreMoviesIn(ResultSet resultSet) throws SQLException {

            return Stream.generate(()-> getFilm(resultSet)).takeWhile(Objects::nonNull);
        }


    private Movie getFilm(ResultSet resultSet){
        try {
            return resultSet.next() ? getMovie(resultSet) : null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    private Movie getMovie(ResultSet resultSet) throws SQLException {
        return new Movie(resultSet.getString(1), resultSet.getString(2)
                , resultSet.getString(3), resultSet.getString(4),
                toBoolean(resultSet.getInt(5)), resultSet.getInt(6),
                resultSet.getInt(7), resultSet.getInt(8), StringToArray(resultSet.getString(9)));
    }

    private String[] StringToArray(String string) {
        return string.split(",");
    }

    private boolean toBoolean(int anInt) {
        return anInt == 1 ? true : false;
    }
}
