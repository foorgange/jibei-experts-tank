package com.jd.tecachieve.service.impl;

import com.jd.tecachieve.mapper.PatentMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatentServiceImplTest
{
    @Mock
    private PatentMapper patentMapper;

    @InjectMocks
    private PatentServiceImpl patentService;

    @Test
    void shouldRejectUnknownPatentListFields()
    {
        assertThrows(IllegalArgumentException.class, () -> patentService.updatePatentFields(
                1L, "NumberOne = 1, id = 2", "value", null, null));
        assertThrows(IllegalArgumentException.class, () -> patentService.updatePatentFields(
                1L, null, null, "OneCount, id = 2", 1));
        verifyNoInteractions(patentMapper);
    }

    @Test
    void shouldRejectEmptyPatentListUpdate()
    {
        assertThrows(IllegalArgumentException.class,
                () -> patentService.updatePatentFields(1L, null, null, null, null));
        verifyNoInteractions(patentMapper);
    }

    @Test
    void shouldAcceptWhitelistedPatentListFields()
    {
        when(patentMapper.updateDynamicFields(1L, "NumberOne", "name", "OneCount", 2)).thenReturn(1);

        assertTrue(patentService.updatePatentFields(1L, "NumberOne", "name", "OneCount", 2));
        verify(patentMapper).updateDynamicFields(1L, "NumberOne", "name", "OneCount", 2);
    }

    @Test
    void shouldRejectUnknownPatentStatisticsFields()
    {
        assertThrows(IllegalArgumentException.class,
                () -> patentService.updateField(1L, "inventionTotal = 0", 10));
        verifyNoInteractions(patentMapper);
    }

    @Test
    void shouldRejectEmptyOrUnknownPatentTotalUpdates()
    {
        assertThrows(IllegalArgumentException.class,
                () -> patentService.updatePatentTotalByYear("2024", Collections.emptyMap()));
        assertThrows(IllegalArgumentException.class, () -> patentService.updatePatentTotalByYear(
                "2024", Collections.singletonMap("transfers = 0", 10)));
        verifyNoInteractions(patentMapper);
    }

    @Test
    void shouldAcceptWhitelistedPatentTotalFields()
    {
        when(patentMapper.updatePatentTotalByYear("2024", Collections.singletonMap("transfers", 1))).thenReturn(1);

        assertEquals(1, patentService.updatePatentTotalByYear(
                "2024", Collections.singletonMap("transfers", 1)));
    }
}
