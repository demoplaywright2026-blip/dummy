package in.stackroute.controller;


import in.stackroute.dto.MovieRequestDTO;
import in.stackroute.dto.MovieResponseDTO;
import in.stackroute.entity.Movie;
import in.stackroute.exception.MovieAlreadyExistException;
import in.stackroute.exception.MovieNotFoundException;
import in.stackroute.service.MovieService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Movies",
        description = "APIs for creating, retrieving, updating and deleting movies in the movie catalog."
)

//Controller handled Request and Response that flow between Client and Server(Service)
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class MovieController {

private final MovieService movieService;

//
//    public MovieController(MovieService movieService) {
//        this.movieService = movieService;
//    }

    /**
     * Internal health check /test endpoint.
     * Hidden from Swagger because this is not a business API.
     */
    @Hidden
    @GetMapping("/hello")
    public String server() {
        return "Movie Services is up and Running";
    }



//    Add a Movie

    @Operation(
            summary = "Create a new movie",
            description = """
                    Creates a new movie in the movie catalog.
~                    
                    The movie ID must be unique. If a movie with the supplied
                    ID already exists, the API returns HTTP 409 Conflict.
                    """,
            operationId = "createMovie"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Movie created successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = MovieResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid movie data supplied in the request",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "A movie with the supplied ID already exists",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected internal server error",
                    content = @Content
            )
    })
    @PostMapping(
            value = "/movies",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )

    public ResponseEntity<MovieResponseDTO> addMovie(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Movie information required to create a new movie.",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = MovieRequestDTO.class)
                    )
            )

            @Valid @RequestBody MovieRequestDTO movie) throws MovieAlreadyExistException
    {
//    {
//        Movie newMovie=null;
//        try {
//            newMovie=movieService.addMovie(movie);
//        } catch (MovieAlreadyExistException e) {
//            return new ResponseEntity<String>(e.getMessage());
//        }
//        return new ResponseEntity<Movie>(newMovie);

        MovieResponseDTO     newMovie=movieService.addMovie(movie);
        return ResponseEntity.status(HttpStatus.CREATED).body(newMovie);

    }

//    Getting all the Movie

    @Operation(
            summary = "Get all movies",
            description = "Returns all movies currently available in the movie catalog.",
            operationId = "getAllMovies"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Movies retrieved successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(
                                    schema = @Schema(implementation = MovieResponseDTO.class)
                            )
                    )
            ),


            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected internal server error",
                    content = @Content
            )
    })
    @GetMapping(
            value = "/movies",
            produces = MediaType.APPLICATION_JSON_VALUE
    )

    public ResponseEntity<List<MovieResponseDTO>> getAll()
    {
        List<MovieResponseDTO> movies=movieService.getAll();
//        return ResponseEntity.ok(movies);
        return ResponseEntity.ok().body(movies);


    }
//    Getting Movie By Movie Id
@Operation(
        summary = "Get a movie by ID",
        description = "Retrieves a single movie using its unique movie ID.",
        operationId = "getMovieById"
)
@ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "Movie retrieved successfully",
                content = @Content(
                        mediaType = MediaType.APPLICATION_JSON_VALUE,
                        schema = @Schema(implementation = MovieResponseDTO.class)
                )
        ),
        @ApiResponse(
                responseCode = "400",
                description = "Invalid movie ID supplied",
                content = @Content
        ),
        @ApiResponse(
                responseCode = "404",
                description = "Movie not found",
                content = @Content
        ),
        @ApiResponse(
                responseCode = "500",
                description = "Unexpected internal server error",
                content = @Content
        )
})
@GetMapping(
        value = "/movies/{id}",
        produces = MediaType.APPLICATION_JSON_VALUE
)// here id is a Path Parameter which is Attached to the URL

    public ResponseEntity<MovieResponseDTO> getMovieById(
        @Parameter(
                name = "id",
                description = "Unique identifier of the movie.",
                required = true,
                in = ParameterIn.PATH,
                example = "101",
                schema = @Schema(
                        type = "integer",
                        format = "int64",
                        minimum = "1"
                )
        )

            @PathVariable("id") Long movieId) throws MovieNotFoundException
    {
        return ResponseEntity.ok(movieService.getMovieById(movieId));
    }


    @Operation(
            summary = "Get movies by genre",
            description = """
                    Retrieves all movies belonging to the specified genre.
                    
                    The genre comparison behavior depends on the implementation
                    of the movie service and repository.
                    """,
            operationId = "getMoviesByGenre"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Movies matching the specified genre retrieved successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(
                                    schema = @Schema(implementation = MovieResponseDTO.class)
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid genre supplied",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "No movies found for the specified genre",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected internal server error",
                    content = @Content
            )
    })
    @GetMapping(
            value = "/movies/genre/{genre}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )    // here genre is a Path Parameter which is Attached to the URL

    public ResponseEntity<List<MovieResponseDTO>> getMovieByGenre(
            @Parameter(
                    name = "genre",
                    description = "Genre used to filter movies.",
                    required = true,
                    in = ParameterIn.PATH,
                    example = "Sci-Fi",
                    schema = @Schema(
                            type = "string",
                            minLength = 1
                    )
            )
            @PathVariable("genre") String genre) throws MovieNotFoundException
    {
        return ResponseEntity.ok(movieService.getMovieByGenre(genre));
    }

//    Update an existing movie
    @Operation(
            summary = "Update an existing movie",
            description = """
                    Updates the details of an existing movie.
                    
                    The movie identified by the supplied ID must already exist.
                    """,
            operationId = "updateMovie"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Movie updated successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = MovieResponseDTO.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid movie data supplied",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Movie to update was not found",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected internal server error",
                    content = @Content
            )
    })
    @PutMapping(
            value = "/movies/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )

    public ResponseEntity<MovieResponseDTO> updateMovie(
            @Parameter(
                    name = "id",
                    description = "Unique identifier of the movie to update.",
                    required = true,
                    in = ParameterIn.PATH,
                    example = "101",
                    schema = @Schema(
                            type = "integer",
                            format = "int64",
                            minimum = "1"
                    )
            )

            @PathVariable("id") Long movieId,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Updated movie information.",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = MovieRequestDTO.class)
                    )
            )
            @Valid @RequestBody MovieRequestDTO movieToBeUpdated) throws MovieNotFoundException
    {
        return ResponseEntity.ok(movieService.updateMovie(movieId,movieToBeUpdated));

    }

//    Delete a movie
@Operation(
        summary = "Delete a movie",
        description = "Permanently removes the specified movie from the movie catalog.",
        operationId = "deleteMovie"
)
@ApiResponses({
        @ApiResponse(
                responseCode = "204",
                description = "Movie deleted successfully"
        ),
        @ApiResponse(
                responseCode = "400",
                description = "Invalid movie ID supplied",
                content = @Content
        ),
        @ApiResponse(
                responseCode = "404",
                description = "Movie to delete was not found",
                content = @Content
        ),
        @ApiResponse(
                responseCode = "500",
                description = "Unexpected internal server error",
                content = @Content
        )
})
@DeleteMapping("/movies/{id}")

    public ResponseEntity<Void> deleteMovie(
        @Parameter(
                name = "id",
                description = "Unique identifier of the movie to delete.",
                required = true,
                in = ParameterIn.PATH,
                example = "101",
                schema = @Schema(
                        type = "integer",
                        format = "int64",
                        minimum = "1"
                )
        )
            @PathVariable("id") Long movieId) throws MovieNotFoundException
    {
        movieService.deleteMovie(movieId);
        return ResponseEntity.noContent().build();

    }

}
