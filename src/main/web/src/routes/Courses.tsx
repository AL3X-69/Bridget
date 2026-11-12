import {type FC, type MouseEvent, useState} from "react";
import {useData} from "../providers/DataProvider.tsx";
import {DataGrid, type GridColDef, type GridRenderCellParams} from "@mui/x-data-grid";
import {format, isBefore, parseJSON} from "date-fns";
import {
    Button,
    Checkbox,
    Chip,
    FormControl,
    FormControlLabel,
    FormHelperText,
    MenuItem, type PopoverPosition,
    Select,
    Stack
} from "@mui/material";
import {Icon} from "@iconify/react";
import {getTextColor} from "../utils/style.ts";
import "./Courses.scss";
import CourseMenu from "../components/CourseMenu.tsx";
import type {Course, Subject} from "../types/data.ts";

const HEADERS: GridColDef[] = [
    {
        field: "id",
        headerName: "ID"
    },
    {
        field: "name",
        headerName: "Name",
        flex: 2
    },
    {
        field: "subject",
        headerName: "Subject",
        flex: 1,
        valueGetter: (v: Subject | null) => {
            if (!v) return null;
            return v.name;
        },
        renderCell: (params: GridRenderCellParams<Course>) => {
            const s = params.row.subject;
            if (!s) return <Chip label={"No subject"}/>;
            return <Chip icon={<Icon icon={s.icon} color={getTextColor(s.color)}/>}
                         sx={{backgroundColor: s.color, color: getTextColor(s.color)}}
                         label={s.name}/>;
        }
    },
    {
        field: "start_time",
        headerName: "Start Time",
        flex: 1,
        valueGetter: (v: string) => {
            return parseJSON(v);
        },
        valueFormatter: (v: Date) => {
            return format(v, "dd/MM/yyyy HH:mm");
        }
    },
    {
        field: "end_time",
        headerName: "End Time",
        flex: 1,
        valueGetter: (v: string) => {
            return parseJSON(v);
        },
        valueFormatter: (v: Date) => {
            return format(v, "dd/MM/yyyy HH:mm");
        }
    },
    {
        field: "written",
        headerName: "Done",
        renderCell: (params: GridRenderCellParams<Course>) => params.row.written
            ? <Icon icon={"mdi:check"} color={"#32CD32"} fontSize={25}/>
            : <Icon icon={"mdi:close"} color={"#CE2029"} fontSize={25}/>,
    },
    {
        field: "page",
        flex: 1,
        headerName: "Notion Page",
        renderCell: (params: GridRenderCellParams<Course>) => {
            if (!params.row.page) return null;
            if (params.row.page === "NONE") return "Notion disabled";
            return (
                <Button variant="outlined"
                        onClick={() => window.open("https://www.notion.so/alex6/" + params.row.page, "_blank")?.focus()}>
                    Open page
                </Button>
            );
        }
    }
];

interface FilterState {
    subjectFilter: string,
    showFutureClasses: boolean,
    showDisabled: boolean
}

const Courses: FC = () => {
    const data = useData();
    const [filterState, setFilterState] = useState<FilterState>({
        subjectFilter: "",
        showFutureClasses: false,
        showDisabled: false
    });
    const [selectedRow, setSelectedRow] = useState<Course | null>(null);
    const [anchor, setAnchor] = useState<PopoverPosition>();

    const handleContextMenu = (event: MouseEvent) => {
        event.preventDefault();
        for (const course of data.courses) {
            if (course.id === event.currentTarget.getAttribute("data-id")) {
                setSelectedRow(course);
                break;
            }
        }
        if (selectedRow == null) return;
        setAnchor({
            left: event.clientX - 2,
            top: event.clientY - 4
        });

    };

    const handleClose = () => {
        setAnchor(undefined);
        setSelectedRow(null);
    };

    return (
        <>
            <Stack direction="row">
                <FormControl sx={{m: 1, minWidth: 120}}>
                    <Select
                        value={filterState.subjectFilter}
                        onChange={e => setFilterState({
                            ...filterState,
                            subjectFilter: e.target.value
                        })}
                        displayEmpty
                        inputProps={{'aria-label': 'Without label'}}
                    >
                        <MenuItem value="">
                            <b>All</b>
                        </MenuItem>
                        {data.subjects.map(s => (<MenuItem value={s.name}>{s.name}</MenuItem>))}
                    </Select>
                    <FormHelperText>Filter Subject</FormHelperText>
                </FormControl>
                <FormControlLabel sx={{m: 1}} label="Show future classes" control={
                    <Checkbox value={filterState.showFutureClasses}
                              onChange={e => setFilterState({
                                  ...filterState,
                                  showFutureClasses: e.target.checked
                              })}/>
                }/>
                <FormControlLabel sx={{m: 1}} label="Show disabled classes" control={
                    <Checkbox value={filterState.showDisabled}
                              onChange={e => setFilterState({
                                  ...filterState,
                                  showDisabled: e.target.checked
                              })}/>
                }/>
            </Stack>
            <DataGrid columns={HEADERS}
                      initialState={{sorting: {sortModel: [{field: "start_time", sort: "asc"}]}}}
                      slotProps={{
                          row: {
                              onContextMenu: handleContextMenu
                          }
                      }}
                      rows={
                          data.courses.filter(
                              v => filterState.subjectFilter == "" ? true
                                  : v.subject?.name == filterState.subjectFilter
                          ).filter(
                              v => filterState.showFutureClasses || isBefore(parseJSON(v.end_time), new Date())
                          ).filter(
                              v => filterState.showDisabled || v.page !== "NONE"
                          )
                      }/>
            <CourseMenu open={anchor !== undefined} anchor={anchor} course={selectedRow} handleClose={handleClose}/>
        </>
    );
};

export default Courses;
