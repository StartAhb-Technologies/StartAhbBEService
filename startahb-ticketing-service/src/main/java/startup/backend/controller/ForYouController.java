    package startup.backend.controller;

    import lombok.RequiredArgsConstructor;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.*;
    import startup.backend.dto.ForYouResponse;
    import startup.backend.enums.ForYouFilter;
    import startup.backend.service.ForYouService;
    import startup.backend.util.CurrentUserResolver;

    @RestController
    @RequestMapping("/api/for-you")
    @RequiredArgsConstructor
//    @CrossOrigin(origins = "http://localhost:4200")
    public class ForYouController {

        private final ForYouService forYouService;

        private final CurrentUserResolver currentUserResolver;


        // =========================================================
        // GET FOR YOU DASHBOARD
        // =========================================================

        @GetMapping
        public ResponseEntity<ForYouResponse> getForYou(
                @RequestParam(
                        defaultValue = "RECOMMENDED"
                )
                ForYouFilter filter
        ) {

            Long userId =
                    currentUserResolver.getCurrentUserId();


            return ResponseEntity.ok(
                    forYouService.getForYou(
                            userId,
                            filter
                    )
            );
        }


        // =========================================================
        // MARK TASK AS VIEWED
        // =========================================================

        @PostMapping("/tasks/{taskId}/view")
        public ResponseEntity<Void> markViewed(
                @PathVariable Long taskId
        ) {

            Long userId =
                    currentUserResolver.getCurrentUserId();


            forYouService.markTaskViewed(
                    userId,
                    taskId
            );


            return ResponseEntity.ok().build();
        }


        // =========================================================
        // STAR / UNSTAR TASK
        // =========================================================

        @PatchMapping("/tasks/{taskId}/star")
        public ResponseEntity<Void> updateStarred(
                @PathVariable Long taskId,
                @RequestParam boolean starred
        ) {

            Long userId =
                    currentUserResolver.getCurrentUserId();


            forYouService.updateStarred(
                    userId,
                    taskId,
                    starred
            );


            return ResponseEntity.ok().build();
        }


        // =========================================================
        // MARK TASK AS WORKED ON
        // =========================================================

        @PostMapping("/tasks/{taskId}/worked-on")
        public ResponseEntity<Void> markWorkedOn(
                @PathVariable Long taskId
        ) {

            Long userId =
                    currentUserResolver.getCurrentUserId();


            forYouService.markTaskWorkedOn(
                    userId,
                    taskId
            );


            return ResponseEntity.ok().build();
        }
    }