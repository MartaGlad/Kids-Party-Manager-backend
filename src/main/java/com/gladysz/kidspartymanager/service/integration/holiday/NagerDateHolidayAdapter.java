package com.gladysz.kidspartymanager.service.integration.holiday;

import com.gladysz.kidspartymanager.dto.holiday.NagerDateHolidayDto;
import com.gladysz.kidspartymanager.exception.externalapi.ExternalApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Arrays;
import java.util.List;

@Component
public class NagerDateHolidayAdapter implements HolidayProvider {

    private final RestClient restClient;
    private static final Logger LOGGER = LoggerFactory.getLogger(NagerDateHolidayAdapter.class);

    @Value("${external.api.nager-date.url}")
    private String nagerDateUrl;


    public NagerDateHolidayAdapter(
            RestClient restClient,
            @Value("${external.api.nager-date.url}") String nagerDateUrl) {

        this.restClient = restClient;
        this.nagerDateUrl = nagerDateUrl;
    }

    @Override
    public List<NagerDateHolidayDto> getHolidays(int year, String countryCode) {

        try {
            LOGGER.info("Sending request to Nager.Date.");

            NagerDateHolidayDto[] response = restClient.get()
                    .uri(nagerDateUrl, year, countryCode)
                    .retrieve()
                    .body(NagerDateHolidayDto[].class);

            if (response == null || response.length == 0) {
                throw new ExternalApiException("Empty response from Nager.Date received.");
            }

            LOGGER.info("Response from Nager.Date for the year {} received.", year);

            return Arrays.stream(response).toList();

        } catch (RestClientException e) {
            LOGGER.error("Failed to fetch holiday response for the year {} from Nager.Date.", year, e);
            throw new ExternalApiException("Failed to fetch holiday response for the year " + year + " from Nager.Date", e);
        }
    }
}
