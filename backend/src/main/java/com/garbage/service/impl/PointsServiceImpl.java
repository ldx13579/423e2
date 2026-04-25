package com.garbage.service.impl;

import com.garbage.entity.DisposalPoint;
import com.garbage.entity.PointsRecord;
import com.garbage.entity.User;
import com.garbage.repository.DisposalPointRepository;
import com.garbage.repository.PointsRecordRepository;
import com.garbage.repository.UserRepository;
import com.garbage.service.PointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PointsServiceImpl implements PointsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PointsRecordRepository pointsRecordRepository;

    @Autowired
    private DisposalPointRepository disposalPointRepository;

    @Override
    @Transactional
    public PointsRecord earnPoints(Long userId, Integer points, String description, Long disposalPointId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        User user = userOpt.get();
        int beforePoints = user.getPoints();
        int afterPoints = beforePoints + points;
        
        user.setPoints(afterPoints);
        userRepository.save(user);
        
        PointsRecord record = new PointsRecord();
        record.setUser(user);
        record.setType(PointsRecord.Type.EARN);
        record.setPoints(points);
        record.setBeforePoints(beforePoints);
        record.setAfterPoints(afterPoints);
        record.setDescription(description != null ? description : "垃圾分类投放获得积分");
        
        if (disposalPointId != null) {
            Optional<DisposalPoint> pointOpt = disposalPointRepository.findById(disposalPointId);
            pointOpt.ifPresent(record::setDisposalPoint);
        }
        
        return pointsRecordRepository.save(record);
    }

    @Override
    @Transactional
    public PointsRecord spendPoints(Long userId, Integer points, String description, String referenceId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (!userOpt.isPresent()) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        User user = userOpt.get();
        int beforePoints = user.getPoints();
        
        if (beforePoints < points) {
            throw new IllegalArgumentException("积分不足");
        }
        
        int afterPoints = beforePoints - points;
        
        user.setPoints(afterPoints);
        userRepository.save(user);
        
        PointsRecord record = new PointsRecord();
        record.setUser(user);
        record.setType(PointsRecord.Type.SPEND);
        record.setPoints(points);
        record.setBeforePoints(beforePoints);
        record.setAfterPoints(afterPoints);
        record.setDescription(description != null ? description : "积分消费");
        record.setReferenceId(referenceId);
        
        return pointsRecordRepository.save(record);
    }

    @Override
    public List<PointsRecord> getUserPointsHistory(Long userId) {
        return pointsRecordRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public List<PointsRecord> getUserPointsHistoryByType(Long userId, PointsRecord.Type type) {
        return pointsRecordRepository.findByUserIdAndTypeOrderByCreatedAtDesc(userId, type);
    }

    @Override
    public Integer getUserPoints(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        return userOpt.map(User::getPoints).orElse(0);
    }

    @Override
    public User getUserById(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        return userOpt.orElse(null);
    }
}
