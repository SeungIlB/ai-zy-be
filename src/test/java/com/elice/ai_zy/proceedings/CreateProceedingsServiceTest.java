package com.elice.ai_zy.proceedings;

import com.elice.ai_zy.global.exception.CustomException;
import com.elice.ai_zy.global.exception.ErrorType;
import com.elice.ai_zy.proceedings.dto.BaseProceedingsDTO;
import com.elice.ai_zy.proceedings.entity.Proceedings;
import com.elice.ai_zy.proceedings.service.impl.CreateAndUpdateProceedingsServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateProceedingsServiceTest extends BaseProceedingsServiceTest{

    @InjectMocks
    private CreateAndUpdateProceedingsServiceImpl createProceedingsService;


    @Test
    void createProceedings_Success() {
        Proceedings proceedings = Proceedings.builder()
                .title(validDto.getTitle())
                .contents(validDto.getContents())
                .tags(validDto.getTags())
                .owner(validDto.getOwnerName())
                .attendeeNames(validDto.getAttendees())
                .project(mockProject)
                .build();

        when(proceedingsRepository.save(any(Proceedings.class))).thenReturn(proceedings);

        Proceedings result = createProceedingsService.createProceedings(validDto, mockProject.getId(), mockJwt);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo(validDto.getTitle());
        assertThat(result.getOwner()).isEqualTo(validDto.getOwnerName());
        verify(proceedingsRepository, times(1)).save(any(Proceedings.class));
    }

    @Test
    void createProceedings_ProjectNotFound() {
        when(entityFinderService.findProjectById("invalidProjectId"))
                .thenThrow(new CustomException(ErrorType.PROJECT_NOT_FOUND));

        CustomException exception = assertThrows(CustomException.class,
                () -> createProceedingsService.createProceedings(validDto, "invalidProjectId", mockJwt));

        assertThat(exception.getErrorType()).isEqualTo(ErrorType.PROJECT_NOT_FOUND);
    }

    @Test
    void createProceedings_Unauthorized() {
        when(entityFinderService.findUserByJwt(mockJwt))
                .thenThrow(new CustomException(ErrorType.UNAUTHORIZED));

        CustomException exception = assertThrows(CustomException.class,
                () -> createProceedingsService.createProceedings(validDto, mockProject.getId(), mockJwt));

        assertThat(exception.getErrorType()).isEqualTo(ErrorType.UNAUTHORIZED);
    }

    @Test
    void createProceedings_Invalid_ProceedingsDTO() {
        doThrow(new CustomException(ErrorType.INVALID_PROCEEDINGS_DTO))
                .when(entityFinderService).validateProceedingsDto(any(BaseProceedingsDTO.class));

        CustomException exception = assertThrows(CustomException.class,
                () -> createProceedingsService.createProceedings(validDto, mockProject.getId(), mockJwt));

        assertThat(exception.getErrorType()).isEqualTo(ErrorType.INVALID_PROCEEDINGS_DTO);
    }
}
