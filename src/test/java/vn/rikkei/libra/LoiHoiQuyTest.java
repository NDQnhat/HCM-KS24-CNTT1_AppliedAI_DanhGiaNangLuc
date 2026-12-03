package vn.rikkei.libra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LoiHoiQuyTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void timSachTheoTenVaTacGiaKhongPhanBietHoaThuong() throws Exception {
        mvc.perform(get("/api/books").param("keyword", "holmes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Sherlock Holmes Toàn Tập"));

        mvc.perform(get("/api/books").param("keyword", "hawking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void hanTraLaMuoiBonNgaySauNgayMuon() throws Exception {
        MvcResult result = mvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\":1,\"readerEmail\":\"reader@example.com\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode loan = objectMapper.readTree(result.getResponse().getContentAsString());
        assertEquals(LocalDate.now().plusDays(14).toString(), loan.get("dueDate").asText());
    }

    @Test
    void traSachLamTangSoBanConLai() throws Exception {
        MvcResult result = mvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\":1,\"readerEmail\":\"reader@example.com\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode loan = objectMapper.readTree(result.getResponse().getContentAsString());
        mvc.perform(post("/api/loans/" + loan.get("id").asLong() + "/return"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableCopies").value(3));
    }
}
