package com.skippit.rest.upload;

import com.skippit.service.file.storage.MediaUrls;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.skippit.security.model.AuthUser;
import com.skippit.security.utils.CurrentUser;
import com.skippit.dto.file.IFileDto;
import com.skippit.dto.file.MediaMetadata;
import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.service.file.UploadFacade;
import com.skippit.service.product.crew.CrewService;
import com.skippit.transform.TransformFile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping(value = "/api/media")
public class UploadRest {
    private final MediaUrls mediaUrls;

    private final UploadFacade uploadFacade;
    private final CrewService crewService;
    private final ObjectMapper objectMapper;

    public UploadRest(UploadFacade uploadFacade, CrewService crewService, MediaUrls mediaUrls, ObjectMapper objectMapper) {
        this.mediaUrls = mediaUrls;
        this.crewService = crewService;
        this.uploadFacade = uploadFacade;
        this.objectMapper = objectMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IFileDto upload(
            @CurrentUser AuthUser user,
            @RequestParam UploadType uploadType,
            @RequestParam MultipartFile file,
            @RequestParam(required = false) Long owner,
            @RequestParam(required = false) String meta
        ) throws IOException
    {
        if ( file == null || file.isEmpty() ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        MediaMetadata mediaMeta = meta == null ? null : objectMapper.readValue(meta, MediaMetadata.class);

        List<SkippitFile.ContentType> allowedContentTypes = Arrays.asList(SkippitFile.ContentType.values());
        SkippitFile.ContentType contentType = SkippitFile.ContentType.get(file.getContentType());

        if (!allowedContentTypes.contains(contentType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        Long mediaOwner = owner != null ? owner : user.getId();
        if (!canUploadFor(user, uploadType, mediaOwner)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        SkippitFile skippitFile = uploadFacade.upload(mediaOwner, uploadType, file, mediaMeta);

        return TransformFile.toDto(skippitFile, mediaUrls);
    }

    @DeleteMapping(value = "/{id}")
    public void deletePhoto(@CurrentUser AuthUser user, @PathVariable Long id) {
        uploadFacade.delete(user, id);
    }

    private boolean canUploadFor(AuthUser user, UploadType uploadType, Long owner) {
        if (user.isAdmin()) {
            return true;
        }
        return switch (uploadType) {
            case USER -> owner.equals(user.getId());
            case COMPANY_LOGO -> true;
            case CV, GALLERY, QUALIFICATION, IDENTITY_CARD -> crewService.isOwner(user, owner);
        };
    }
}
