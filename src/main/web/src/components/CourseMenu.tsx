import {type FC, useState} from "react";
import {useData} from "../providers/DataProvider.tsx";
import SubjectDialog from "./modals/SubjectDialog.tsx";
import {useDialog} from "../providers/DialogProvider.tsx";
import {Menu, MenuItem, type PopoverPosition} from "@mui/material";
import type {Course} from "../types/data.ts";

interface CourseMenuProps {
    anchorEl?: HTMLElement,
    anchor?: PopoverPosition,
    open: boolean,
    course: Course | null,
    handleClose: () => void,
}

const CourseMenu: FC<CourseMenuProps> = ({anchorEl, anchor, handleClose, open, course}) => {
    const [subjectModalOpen, setSubjectModalOpen] = useState(false);
    const data = useData();
    const dialog = useDialog();

    if (open && anchor == undefined && anchorEl == undefined) throw Error("Anchor Element or Anchor must be specified");
    if (open && course == null) throw Error("Course is null");
    if (course == null) return null;

    return (
        <>
            <Menu id="course-menu"
                  anchorEl={anchorEl}
                  anchorPosition={anchor}
                  anchorReference={anchorEl ? "anchorEl" : "anchorPosition"}
                  open={open}
                  onClose={handleClose}>
                {
                    course.page != null ? <>
                        <MenuItem onClick={() => {
                            if (course.page) window.open("https://www.notion.so/alex6/" + course.page, "_blank")
                                ?.focus();
                        }}>
                            View page
                        </MenuItem>
                        {
                            !course.written && <MenuItem onClick={() => {
                                handleClose();
                                fetch(`/api/courses/${course.id}/close`, {
                                    method: "POST",
                                    headers: {
                                        "Content-Type": "application/json",
                                    }
                                }).then(data.refresh);
                            }}>
                                Mark as written
                            </MenuItem>
                        }
                    </> : <>
                        <MenuItem onClick={() => dialog.ask("Please enter notion page id")
                            .then(([r, close]) =>
                                fetch("/api/courses/" + course.id, {
                                    method: "PATCH",
                                    headers: {
                                        "Content-Type": "application/json",
                                    },
                                    body: JSON.stringify({
                                        page: r
                                    })
                                }).then(data.refresh).then(handleClose).then(close))
                        }>
                            Link page
                        </MenuItem>
                        <MenuItem onClick={() => {
                            handleClose();
                            fetch(`/api/courses/${course.id}/create`, {
                                method: "POST",
                                headers: {
                                    "Content-Type": "application/json",
                                }
                            }).then(d => d.json())
                                .then((c: Course) => {
                                    if (c.page)
                                        window.open("https://www.notion.so/alex6/" + c.page, "_blank")?.focus();
                                }).then(data.refresh);
                        }}>
                            Create page
                        </MenuItem>
                        <MenuItem onClick={() => {
                            handleClose();
                            fetch(`/api/courses/${course.id}`, {
                                method: "DELETE",
                                headers: {
                                    "Content-Type": "application/json",
                                }
                            }).then(data.refresh);
                        }}>
                            Delete course
                        </MenuItem>
                    </>
                }
                {
                    !course.page && <MenuItem onClick={() => {
                        handleClose();
                        fetch("/api/courses/" + course.id, {
                            method: "PATCH",
                            headers: {
                                "Content-Type": "application/json",
                            },
                            body: JSON.stringify({
                                page: "NONE"
                            })
                        }).then(data.refresh)
                            .then();
                    }}>Disable page</MenuItem>
                }
                <MenuItem onClick={() => {
                    handleClose();
                    dialog.askNumber("Enter split amount")
                        .then(([n, close]) => fetch(`/api/courses/${course.id}/split`, {
                            method: "POST",
                            headers: {
                                "Content-Type": "application/json",
                            },
                            body: JSON.stringify({n})
                        }).then(data.refresh).then(close));
                }}>Split course</MenuItem>
                <MenuItem onClick={() => dialog.ask("Please enter new name")
                    .then(([r, close]) =>
                        fetch("/api/courses/" + course.id, {
                            method: "PATCH",
                            headers: {
                                "Content-Type": "application/json",
                            },
                            body: JSON.stringify({
                                name: r
                            })
                        }).then(data.refresh).then(handleClose).then(close))
                }>
                    Rename page
                </MenuItem>
                <MenuItem onClick={() => {
                    setSubjectModalOpen(true);
                }}>
                    Set Subject
                </MenuItem>
            </Menu>
            <SubjectDialog open={subjectModalOpen}
                           handleClose={() => setSubjectModalOpen(false)}
                           handleSuccess={sub => {
                               fetch("/api/courses/" + course.id, {
                                   method: "PATCH",
                                   headers: {
                                       "Content-Type": "application/json",
                                   },
                                   body: JSON.stringify({
                                       subjectId: sub.id
                                   })
                               }).then(() => {
                                   setSubjectModalOpen(false);
                                   handleClose();
                                   return data.refresh();
                               }).then();
                           }}/>
        </>
    );
};

export default CourseMenu;
