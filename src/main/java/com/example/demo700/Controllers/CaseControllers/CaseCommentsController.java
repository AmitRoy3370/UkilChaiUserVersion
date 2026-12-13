package com.example.demo700.Controllers.CaseControllers;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo700.Model.CaseModels.CaseComments;
import com.example.demo700.Services.CaseServices.CaseCommentsService;

@RestController
@RequestMapping("/api/case-comments")
public class CaseCommentsController {

    @Autowired
    private CaseCommentsService caseCommentsService;

    // ==================== CREATE ====================

    @PostMapping("/add")
    public ResponseEntity<?> addCaseComments(@RequestBody CaseComments caseComments,
                                             @RequestParam String userId) {
        try {
            if (caseComments == null || userId == null || caseComments.getComment() == null) {
                return ResponseEntity.badRequest()
                        .body("False request: caseComments, userId and comment must not be null.");
            }

            CaseComments saved = caseCommentsService.addcaseComments(caseComments, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);

        } catch (NullPointerException e) {
            return ResponseEntity.badRequest().body("Null value error: " + e.getMessage());

        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found: " + e.getMessage());

        } catch (ArithmeticException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Save failed: " + e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error while adding comment: " + e.getMessage());
        }
    }

    // ==================== UPDATE ====================

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateCaseComments(@RequestBody CaseComments caseComments,
                                                @RequestParam String userId,
                                                @PathVariable String id) {
        try {
            if (id == null || caseComments == null || userId == null || caseComments.getComment() == null) {
                return ResponseEntity.badRequest()
                        .body("False request: id, caseComments, userId and comment must not be null.");
            }

            CaseComments updated = caseCommentsService.updateCaseComments(caseComments, userId, id);
            return ResponseEntity.ok(updated);

        } catch (NullPointerException e) {
            return ResponseEntity.badRequest().body("Null value error: " + e.getMessage());

        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found: " + e.getMessage());

        } catch (ArithmeticException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Update failed: " + e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error while updating comment: " + e.getMessage());
        }
    }

    // ==================== READ ====================

    @GetMapping("/findById/{id}")
    public ResponseEntity<?> findById(@PathVariable String id) {
        try {
            if (id == null) {
                return ResponseEntity.badRequest().body("False request: id must not be null.");
            }

            CaseComments comments = caseCommentsService.findById(id);
            return ResponseEntity.ok(comments);

        } catch (NullPointerException e) {
            return ResponseEntity.badRequest().body("Null value error: " + e.getMessage());

        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found: " + e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error while fetching comment by id: " + e.getMessage());
        }
    }

    @GetMapping("/findAll")
    public ResponseEntity<?> findAll() {
        try {
            List<CaseComments> comments = caseCommentsService.findAll();
            return ResponseEntity.ok(comments);

        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found: " + e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error while fetching all comments: " + e.getMessage());
        }
    }

    @GetMapping("/findByCaseId/{caseId}")
    public ResponseEntity<?> findByCaseId(@PathVariable String caseId) {
        try {
            if (caseId == null) {
                return ResponseEntity.badRequest().body("False request: caseId must not be null.");
            }

            List<CaseComments> comments = caseCommentsService.findByCaseId(caseId);
            return ResponseEntity.ok(comments);

        } catch (NullPointerException e) {
            return ResponseEntity.badRequest().body("Null value error: " + e.getMessage());

        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found: " + e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error while fetching comments by caseId: " + e.getMessage());
        }
    }

    @PostMapping("/findCaseIdIn")
    public ResponseEntity<?> findCaseIdIn(@RequestBody List<String> casesId) {
        try {
            if (casesId == null || casesId.isEmpty()) {
                return ResponseEntity.badRequest().body("False request: casesId list must not be null or empty.");
            }

            List<CaseComments> comments = caseCommentsService.findCaseIdIn(casesId);
            return ResponseEntity.ok(comments);

        } catch (NullPointerException e) {
            return ResponseEntity.badRequest().body("Null value error: " + e.getMessage());

        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found: " + e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error while fetching comments by caseId list: " + e.getMessage());
        }
    }

    @GetMapping("/findByUserId/{userId}")
    public ResponseEntity<?> findByUserId(@PathVariable String userId) {
        try {
            if (userId == null) {
                return ResponseEntity.badRequest().body("False request: userId must not be null.");
            }

            List<CaseComments> comments = caseCommentsService.findByUserId(userId);
            return ResponseEntity.ok(comments);

        } catch (NullPointerException e) {
            return ResponseEntity.badRequest().body("Null value error: " + e.getMessage());

        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found: " + e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error while fetching comments by userId: " + e.getMessage());
        }
    }

    @PostMapping("/findByUserIdIn")
    public ResponseEntity<?> findByUserIdIn(@RequestBody List<String> userId) {
        try {
            if (userId == null || userId.isEmpty()) {
                return ResponseEntity.badRequest().body("False request: userId list must not be null or empty.");
            }

            List<CaseComments> comments = caseCommentsService.findByUserIdIn(userId);
            return ResponseEntity.ok(comments);

        } catch (NullPointerException e) {
            return ResponseEntity.badRequest().body("Null value error: " + e.getMessage());

        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found: " + e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error while fetching comments by userId list: " + e.getMessage());
        }
    }

    @GetMapping("/findByCommentContainingIgnoreCase")
    public ResponseEntity<?> findByCommentContainingIgnoreCase(@RequestParam String comment) {
        try {
            if (comment == null) {
                return ResponseEntity.badRequest().body("False request: comment must not be null.");
            }

            List<CaseComments> comments = caseCommentsService.findByCommentContainingIgnoreCase(comment);
            return ResponseEntity.ok(comments);

        } catch (NullPointerException e) {
            return ResponseEntity.badRequest().body("Null value error: " + e.getMessage());

        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found: " + e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error while searching comments by text: " + e.getMessage());
        }
    }

    @GetMapping("/findBySendingTimeBefore")
    public ResponseEntity<?> findBySendingTimeBefore(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant sendingTime) {
        try {
            if (sendingTime == null) {
                return ResponseEntity.badRequest().body("False request: sendingTime must not be null.");
            }

            List<CaseComments> comments = caseCommentsService.findBySendingTimeBefore(sendingTime);
            return ResponseEntity.ok(comments);

        } catch (NullPointerException e) {
            return ResponseEntity.badRequest().body("Null value error: " + e.getMessage());

        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found: " + e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error while fetching comments before time: " + e.getMessage());
        }
    }

    @GetMapping("/findBySendingTimeAfter")
    public ResponseEntity<?> findBySendingTimeAfter(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant sendingTime) {
        try {
            if (sendingTime == null) {
                return ResponseEntity.badRequest().body("False request: sendingTime must not be null.");
            }

            List<CaseComments> comments = caseCommentsService.findBySendingTimeAfter(sendingTime);
            return ResponseEntity.ok(comments);

        } catch (NullPointerException e) {
            return ResponseEntity.badRequest().body("Null value error: " + e.getMessage());

        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found: " + e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error while fetching comments after time: " + e.getMessage());
        }
    }

    // ==================== DELETE ====================

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable String id, @RequestParam String userId) {
        try {
            if (id == null || userId == null) {
                return ResponseEntity.badRequest().body("False request: id and userId must not be null.");
            }

            boolean deleted = caseCommentsService.delete(id, userId);
            if (deleted) {
                return ResponseEntity.ok("Case comment deleted successfully.");
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body("Delete failed: comment was not removed.");
            }

        } catch (NullPointerException e) {
            return ResponseEntity.badRequest().body("Null value error: " + e.getMessage());

        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Not found: " + e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error while deleting comment: " + e.getMessage());
        }
    }
}