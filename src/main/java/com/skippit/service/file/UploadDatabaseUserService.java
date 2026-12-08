package com.skippit.service.file;

import com.skippit.model.file.SkippitFile;
import com.skippit.model.file.UploadType;
import com.skippit.model.user.User;
import com.skippit.service.user.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.List;

@Service
public class UploadDatabaseUserService implements UploadDatabaseService {
    private final UserService userService;
    private final SkippitFileService skippitFileService;

    public UploadDatabaseUserService(UserService userService, SkippitFileService skippitFileService) {
        this.userService = userService;
        this.skippitFileService = skippitFileService;
    }

    @Override
    public List<UploadType> getUploadTypes() {
        return Collections.singletonList(UploadType.USER);
    }

    @Override
    public SkippitFile writeToDatabase(
            Long owner,
            SkippitFile skippitFile
    ) {
        skippitFileService.deleteByUser(owner);
        User user = userService.findById(owner)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        skippitFile.setUserDetails(user.getUserDetails());

        return skippitFileService.save(skippitFile);
    }
}
