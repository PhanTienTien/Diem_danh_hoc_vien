package com.tientien.tntt.service.impl;

import com.tientien.common.enums.TeacherPosition;
import com.tientien.common.exception.BusinessException;
import com.tientien.common.exception.ErrorCode;
import com.tientien.common.response.ApiResponse;
import com.tientien.common.util.ValidatorUtil;
import com.tientien.tntt.dto.CreateGLVRequest;
import com.tientien.tntt.dto.UpdateGLVRequest;
import com.tientien.tntt.entity.GLV;
import com.tientien.tntt.repository.GLVRepository;
import com.tientien.tntt.service.GLVService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GLVServiceImpl implements GLVService {
    
    private final GLVRepository glvRepository;
    
    // Manual log variable to bypass @Slf4 issue
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(GLVServiceImpl.class);
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<GLV>> createGLV(CreateGLVRequest request, String createdBy) {
        try {
            validateCreateGLVRequest(request);
            
            if (glvRepository.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
                throw new BusinessException(ErrorCode.PHONE_NUMBER_ALREADY_EXISTS);
            }
            if (glvRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
            }
            
            GLV glv = GLV.builder()
                    .christianName(request.getChristianName())
                    .fullName(request.getFullName())
                    .email(request.getEmail())
                    .phoneNumber(request.getPhoneNumber())
                    .position(request.getPosition())
                    .responsibleClass(request.getResponsibleClass())
                    .responsibleSubject(request.getResponsibleSubject())
                    .truongNghanh(request.getTruongNghanh())
                    .createdBy(createdBy)
                    .build();
            
            GLV savedGLV = glvRepository.save(glv);
            log.info("GLV created: {} - {}", savedGLV.getChristianName(), savedGLV.getFullName());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("GLV created successfully", savedGLV));
                    
        } catch (BusinessException e) {
            log.error("Business error while creating GLV: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while creating GLV: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to create GLV"));
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<GLV>> updateGLV(Long id, UpdateGLVRequest request, String updatedBy) {
        try {
            GLV glv = glvRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.GLV_NOT_FOUND));
            
            if (request.getChristianName() != null) {
                glv.setChristianName(request.getChristianName());
            }
            if (request.getFullName() != null) {
                glv.setFullName(request.getFullName());
            }
            if (request.getEmail() != null) {
                if (!request.getEmail().equals(glv.getEmail()) &&
                    glvRepository.findByEmail(request.getEmail()).isPresent()) {
                    throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
                }
                glv.setEmail(request.getEmail());
            }
            if (request.getPhoneNumber() != null) {
                if (!request.getPhoneNumber().equals(glv.getPhoneNumber()) && 
                    glvRepository.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
                    throw new BusinessException(ErrorCode.PHONE_NUMBER_ALREADY_EXISTS);
                }
                glv.setPhoneNumber(request.getPhoneNumber());
            }
            if (request.getPosition() != null) {
                glv.setPosition(request.getPosition());
            }
            if (request.getResponsibleClass() != null) {
                glv.setResponsibleClass(request.getResponsibleClass());
            }
            if (request.getResponsibleSubject() != null) {
                glv.setResponsibleSubject(request.getResponsibleSubject());
            }
            glv.setTruongNghanh(request.getTruongNghanh());
            
            GLV updatedGLV = glvRepository.save(glv);
            log.info("GLV updated: {} - {}", updatedGLV.getChristianName(), updatedGLV.getFullName());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("GLV updated successfully", updatedGLV));
                    
        } catch (BusinessException e) {
            log.error("Business error while updating GLV: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while updating GLV: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to update GLV"));
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<String>> deleteGLV(Long id) {
        try {
            GLV glv = glvRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.GLV_NOT_FOUND));
            
            glvRepository.delete(glv);
            log.info("GLV deleted: {} - {}", glv.getChristianName(), glv.getFullName());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("GLV deleted successfully", "GLV deleted"));
                    
        } catch (BusinessException e) {
            log.error("Business error while deleting GLV: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while deleting GLV: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to delete GLV"));
        }
    }
    
    @Override
    public ResponseEntity<ApiResponse<GLV>> getGLVById(Long id) {
        try {
            GLV glv = glvRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.GLV_NOT_FOUND));
            log.info("Fetched GLV: {} - {}", glv.getChristianName(), glv.getFullName());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("GLV retrieved successfully", glv));
                    
        } catch (BusinessException e) {
            log.error("Business error while fetching GLV: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while fetching GLV: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch GLV"));
        }
    }
    
    @Override
    public ResponseEntity<ApiResponse<List<GLV>>> getGLVsByPosition(TeacherPosition position) {
        try {
            List<GLV> glvs = glvRepository.findByPosition(position);
            log.info("Fetched {} GLVs with position: {}", glvs.size(), position);
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("GLVs retrieved successfully", glvs));
                    
        } catch (Exception e) {
            log.error("Error while fetching GLVs by position: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch GLVs by position"));
        }
    }
    
    @Override
    public ResponseEntity<ApiResponse<List<GLV>>> getGLVsByClass(String className) {
        try {
            List<GLV> glvs = glvRepository.findByClass(className);
            log.info("Fetched {} GLVs for class: {}", glvs.size(), className);
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("GLVs retrieved successfully", glvs));
                    
        } catch (Exception e) {
            log.error("Error while fetching GLVs by class: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch GLVs by class"));
        }
    }
    
    @Override
    public ResponseEntity<ApiResponse<GLV>> getLeaderByClass(String className) {
        try {
            GLV leader = glvRepository.findLeaderByClass(className)
                    .orElseThrow(() -> new BusinessException(ErrorCode.GLV_NOT_FOUND));
            log.info("Fetched leader for class: {} - {}", className, leader.getFullName());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Leader retrieved successfully", leader));
                    
        } catch (BusinessException e) {
            log.error("Business error while fetching leader: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while fetching leader: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch leader"));
        }
    }
    
    @Override
    public ResponseEntity<ApiResponse<List<GLV>>> getAllGLVs(Pageable pageable) {
        try {
            Page<GLV> glvPage = glvRepository.findAll(pageable);
            log.info("Fetched {} GLVs", glvPage.getTotalElements());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("GLVs retrieved successfully", glvPage.getContent()));
                    
        } catch (Exception e) {
            log.error("Error while fetching all GLVs: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch GLVs"));
        }
    }
    
    @Override
    public ResponseEntity<ApiResponse<List<GLV>>> searchGLV(String keyword) {
        try {
            List<GLV> glvs = glvRepository.searchGLV(keyword);
            log.info("Search completed with {} results", glvs.size());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("GLV search completed successfully", glvs));
                    
        } catch (Exception e) {
            log.error("Error while searching GLVs: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to search GLVs"));
        }
    }
    
    @Override
    public ResponseEntity<ApiResponse<List<GLV>>> getAllLeaders() {
        try {
            List<GLV> leaders = glvRepository.findAllLeaders();
            log.info("Fetched {} leaders", leaders.size());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Leaders retrieved successfully", leaders));
                    
        } catch (Exception e) {
            log.error("Error while fetching leaders: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch leaders"));
        }
    }
    
    private void validateCreateGLVRequest(CreateGLVRequest request) {
        ValidatorUtil.validateNotBlank(request.getChristianName(), "Christian name");
        ValidatorUtil.validateNotBlank(request.getFullName(), "Full name");
        ValidatorUtil.validateNotBlank(request.getEmail(), "Email");
        ValidatorUtil.validateNotBlank(request.getPhoneNumber(), "Phone number");
    }
}
