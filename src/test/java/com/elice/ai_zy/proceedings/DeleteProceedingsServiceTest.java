package com.elice.ai_zy.proceedings;

import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.service.impl.DeleteAndRestoreProceedingsServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.UUID;
import static com.elice.ai_zy.global.tag.GlobalTag.일반;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteProceedingsServiceTest extends BaseProceedingsServiceTest{

    @InjectMocks
    private DeleteAndRestoreProceedingsServiceImpl deleteAndRestoreProceedingsService;


    @Test
    void deleteProceedingTest_ProjectNotFound() {
        String proceedingId = UUID.randomUUID().toString();
        String projectId = UUID.randomUUID().toString();

        when(entityFinderService.findProjectById(projectId))
                .thenThrow(new CustomException(ErrorType.PROJECT_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class, () -> {
            deleteAndRestoreProceedingsService.deleteProceeding(proceedingId, projectId, mockJwt);
        });

        assertEquals(ErrorType.PROJECT_NOT_FOUND.getMessage(), exception.getMessage());
        verify(entityFinderService, times(1)).findProjectById(projectId);
        verify(entityFinderService, never()).findProceedingsById(anyString()); // 실행되지 않아야 함
    }

    @Test
    void deleteProceedingTest_ProceedingsNotFound() {
        String proceedingId = UUID.randomUUID().toString();
        String projectId = UUID.randomUUID().toString();

        when(entityFinderService.findProjectById(projectId)).thenReturn(mockProject);
        when(entityFinderService.findProceedingsById(proceedingId))
                .thenThrow(new CustomException(ErrorType.PROCEEDINGS_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class, () -> {
            deleteAndRestoreProceedingsService.deleteProceeding(proceedingId, projectId, mockJwt);
        });

        assertEquals(ErrorType.PROCEEDINGS_NOT_FOUND.getMessage(), exception.getMessage());
        verify(entityFinderService, times(1)).findProjectById(projectId);
        verify(entityFinderService, times(1)).findProceedingsById(proceedingId);
    }

    @Test
    void deleteProceedingTest_Success() {
        String proceedingId = UUID.randomUUID().toString();
        String projectId = UUID.randomUUID().toString();

        Proceedings proceedings = Proceedings.builder()
                .proceedingsId(proceedingId)
                .title("테스트 회의록")
                .contents("테스트 회의록 내용")
                .tags(일반)
                .attendeeNames(List.of("김민수", "박수빈"))
                .owner(String.valueOf(new com.auth0.json.mgmt.users.User()))
                .project(mockProject)
                .build();

        when(entityFinderService.findProjectById(projectId)).thenReturn(mockProject);
        when(entityFinderService.findProceedingsById(proceedingId)).thenReturn(proceedings);

        String deletedProceedingId = deleteAndRestoreProceedingsService.deleteProceeding(proceedingId, projectId, mockJwt);

        assertEquals(proceedingId, deletedProceedingId);
        verify(proceedingsRepository, times(1)).save(any(Proceedings.class));

        verify(proceedingsRepository).save(argThat(savedProceedings ->
                savedProceedings.getDeletedAt() != null
        ));
    }
}
