package software.ulpgc.project.application;

import software.ulpgc.project.architecture.viewmode.Histogram;
import software.ulpgc.project.architecture.model.Movie;
import software.ulpgc.project.architecture.viewmode.HistogramBuilder;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.stream.Stream;

public class Main {
    static void main(String[] args) {
        try {
            Connection connection = DriverManager.getConnection("jdbc:sqlite:movies.db");
            connection.setAutoCommit(false);
            IfNotExist(connection);
            Destop.create().display(HistogramBuilder.create(
                    new DataBaseStore(connection).store()).addTitle("Movies by genders").addX("Movies").addY("count").addLegend("Classify by genders").classifyMultiple(Movie::genres)).setVisible(true);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    private static void IfNotExist(Connection connection) throws SQLException {
        if (new File("movies.db").length()>0) {return;}
        new DataBaseRecorder(connection).record(new RemoteMovieLoader(Desarilazer::fromTsv).loadMovies());
    }
}
