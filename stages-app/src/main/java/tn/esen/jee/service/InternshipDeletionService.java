package tn.esen.jee.service;

import tn.esen.jee.dao.InternshipDao;
import tn.esen.jee.model.InternshipStatus;

public class InternshipDeletionService {
    public void delete(long id) {
        InternshipDao dao = InternshipDao.getInstance();
        var internship = dao.findById(id);
        if (internship == null) {
            throw new BusinessException("Internship not found");
        }
        if (internship.getStatus() == InternshipStatus.APPROVED) {
            throw new BusinessException("An approved internship cannot be deleted");
        }
        dao.delete(id);
    }
}
