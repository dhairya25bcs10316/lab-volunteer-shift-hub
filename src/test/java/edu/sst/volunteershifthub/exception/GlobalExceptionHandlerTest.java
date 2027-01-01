package edu.sst.volunteershifthub.exception;

import edu.sst.volunteershifthub.controller.VolunteerShiftController;
import edu.sst.volunteershifthub.service.VolunteerShiftService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    @Test
    void unexpectedServiceFailureReturnsSafeJson() throws Exception {
        VolunteerShiftService service = mock(VolunteerShiftService.class);
        when(service.findById(1L)).thenThrow(new IllegalStateException("simulated private diagnostic"));
        MockMvc api = MockMvcBuilders.standaloneSetup(new VolunteerShiftController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        api.perform(get("/api/listings/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().json("""
                        {
                          "status": 500,
                          "message": "Internal server error",
                          "path": "/api/listings/1",
                          "errors": {}
                        }
                        """, org.springframework.test.json.JsonCompareMode.STRICT));
    }
}
