package tn.esen.jee.rest;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.servlet.http.HttpServletRequest;
import tn.esen.jee.model.AppUser;
import tn.esen.jee.model.Role;
import tn.esen.jee.servlets.WebSupport;
import tn.esen.jee.dao.CompanyDao;
import tn.esen.jee.dao.InternshipDao;
import tn.esen.jee.dao.StudentDao;
import tn.esen.jee.model.Internship;
import tn.esen.jee.model.InternshipStatus;
import tn.esen.jee.service.BusinessException;
import tn.esen.jee.service.InternshipDeletionService;
import tn.esen.jee.service.InternshipService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Path("/conventions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InternshipRestResource {
    private final InternshipService service = InternshipService.getInstance();
    @Context
    private HttpServletRequest request;

    @GET
    public List<InternshipDto> getAll(@QueryParam("program") String program,
                                      @QueryParam("status") String status) {
        InternshipStatus parsedStatus = status == null || status.isBlank()
                ? null : InternshipStatus.valueOf(status.toUpperCase());
        AppUser user = request == null ? null : WebSupport.currentUser(request);
        Long studentId = user != null && user.getRole() == Role.STUDENT ? user.getStudent().getId() : null;
        List<Internship> internships = service.search(null, program, parsedStatus, studentId);
        return internships.stream().map(InternshipDto::from).toList();
    }

    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") long id) {
        Internship internship = InternshipDao.getInstance().findById(id);
        if (internship == null) {
            return Response.status(Response.Status.NOT_FOUND).entity(Map.of("error", "Internship not found")).build();
        }
        return Response.ok(InternshipDto.from(internship)).build();
    }

    @POST
    public Response create(InternshipDto dto) {
        try {
            AppUser user = request == null ? null : WebSupport.currentUser(request);
            Internship created = service.submit(toEntity(dto, user));
            return Response.status(Response.Status.CREATED).entity(InternshipDto.from(created)).build();
        } catch (RuntimeException e) {
            return badRequest(e.getMessage());
        }
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") long id, InternshipDto dto) {
        Internship internship = InternshipDao.getInstance().findById(id);
        if (internship == null) {
            return Response.status(Response.Status.NOT_FOUND).entity(Map.of("error", "Internship not found")).build();
        }
        try {
            internship.setSubject(dto.getSubject());
            internship.setStartDate(LocalDate.parse(dto.getStartDate()));
            internship.setEndDate(LocalDate.parse(dto.getEndDate()));
            internship.setMonthlyAllowance(dto.getMonthlyAllowance());
            Internship saved = InternshipDao.getInstance().save(internship);
            return Response.ok(InternshipDto.from(saved)).build();
        } catch (RuntimeException e) {
            return badRequest(e.getMessage());
        }
    }

    @PUT
    @Path("/{id}/approve")
    public Response approve(@PathParam("id") long id, InternshipDto dto) {
        try {
            Internship approved = service.approve(id, dto.getAcademicSupervisorId(), dto.getCompanySupervisorId());
            return Response.ok(InternshipDto.from(approved)).build();
        } catch (RuntimeException e) {
            return badRequest(e.getMessage());
        }
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") long id) {
        try {
            new InternshipDeletionService().delete(id);
            return Response.noContent().build();
        } catch (RuntimeException e) {
            return badRequest(e.getMessage());
        }
    }

    private Internship toEntity(InternshipDto dto, AppUser user) {
        Internship internship = new Internship();
        internship.setSubject(dto.getSubject());
        internship.setStartDate(LocalDate.parse(dto.getStartDate()));
        internship.setEndDate(LocalDate.parse(dto.getEndDate()));
        internship.setMonthlyAllowance(dto.getMonthlyAllowance());
        Long studentId = user != null && user.getRole() == Role.STUDENT
                ? user.getStudent().getId() : dto.getStudentId();
        internship.setStudent(studentId == null ? null : StudentDao.getInstance().findById(studentId));
        internship.setCompany(CompanyDao.getInstance().findById(dto.getCompanyId()));
        return internship;
    }

    private Response badRequest(String message) {
        return Response.status(Response.Status.BAD_REQUEST).entity(Map.of("error", String.valueOf(message))).build();
    }
}
